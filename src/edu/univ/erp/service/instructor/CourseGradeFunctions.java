package edu.univ.erp.service.instructor;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.service.admin.AdminChangesSettings;

import java.sql.*;
import java.util.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

// This class holds the functions for the functions related to grading of the students
public class CourseGradeFunctions {
    private static final Logger LOGGER = Logger.getLogger(CourseGradeFunctions.class.getName());
    private static String lastError = "";

    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in Grade Function: " + m);
    }
    public static String getLastError(){
        return lastError;
    }

    // Function to compute final grades.
    public static boolean computeFinalGrades(int sectionId) {
        lastError = "";

        // Check to make sure maintenance mode if OFF
        if (AdminChangesSettings.isMaintenanceModeOn()) {
            setError("System is in maintenance mode. Changes are disabled. Cannot compute final grade.");
            return false;
        }

        String queryForComponents = """
                                   SELECT component_id, name 
                                   FROM Erp_db.assessment_components 
                                   WHERE section_id = ?
                                   """;

        String queryForTotalMarks = """
                                    SELECT e.enrollment_id,
                                           e.student_id,
                                           COALESCE(SUM(s.score), 0.0) AS total_marks
                                    FROM Erp_db.enrollments e
                                    LEFT JOIN Erp_db.assessment_scores s ON s.enrollment_id = e.enrollment_id
                                    WHERE e.section_id = ? AND e.status = 'ENROLLED'
                                    GROUP BY e.enrollment_id, e.student_id
                                    """;
        String queryPresentComponentsForEnrollment = """
                                                    SELECT DISTINCT component_id FROM Erp_db.assessment_scores
                                                    WHERE enrollment_id = ? AND score IS NOT NULL
                                                    """;
        String queryToUpsert = """
                INSERT INTO Erp_db.final_grades (enrollment_id, final_marks, final_grade)
                VALUES (?, ?, ?)
                ON CONFLICT (enrollment_id) DO UPDATE
                SET final_marks = EXCLUDED.final_marks, final_grade = EXCLUDED.final_grade
                """;

        Connection con = null;
        boolean originalAutoSetting = true;

        try {
            con = new DatabaseConnector().getConnection();
            originalAutoSetting = con.getAutoCommit();
            con.setAutoCommit(false);

            //given a section id, it makes a map of all the component and their names
            Map<Long, String> compdIdAndNameList = new LinkedHashMap<>();
            try (PreparedStatement ps = con.prepareStatement(queryForComponents)) {
                ps.setInt(1, sectionId);
                try (ResultSet rs = ps.executeQuery()){
                    while (rs.next()) {
                        compdIdAndNameList.put(rs.getLong("component_id"), rs.getString("name"));
                    }
                }
            }

            int currCourseComponentCount = compdIdAndNameList.size();

            if (currCourseComponentCount == 0){
                setError("No assessment components defined for section " + sectionId + ". Cannot compute final grades.");
                con.rollback();
                con.setAutoCommit(originalAutoSetting);
                return false;
            }

            double totalWeight = 0.0;

            // computes total weightage by the current components.
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COALESCE(SUM(component_weight),0) FROM Erp_db.assessment_components WHERE section_id = ?"
            )) {
                ps.setInt(1, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()){
                        totalWeight = rs.getDouble(1);
                    }
                }
            }

            if (Math.abs(totalWeight - 100.0) > 0.001) {
                setError("Component weights for section " + sectionId +
                        " add up to " + totalWeight +
                        "%. They must add up to exactly 100%. Please correct the components.");
                con.rollback();
                con.setAutoCommit(originalAutoSetting);
                return false;
            }


            // totals map stores the enrollment id and final marks
            // enrollment to student maps that enrollment id to student. students enrollment id in different sections can be different

            Map<Long, Double> totals = new LinkedHashMap<>();
            Map<Long, Long> enrollmentToStudent = new HashMap<>();

            try (PreparedStatement ps = con.prepareStatement(queryForTotalMarks)) {
                ps.setInt(1, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long enrollmentId = rs.getLong("enrollment_id");
                        long studentId = rs.getLong("student_id");
                        double total = rs.getDouble("total_marks");
                        totals.put(enrollmentId, total);
                        enrollmentToStudent.put(enrollmentId, studentId);
                    }
                }
            }

            // skipped by student stores a list of the components each student has not been scored for.
            Map<Long, List<String>> notScoredCompPerStudent = new LinkedHashMap<>();
            final int batchSize = Math.max(1, totals.size());
            int count = 0;

            try (PreparedStatement presentPS = con.prepareStatement(queryPresentComponentsForEnrollment);
                 PreparedStatement upsertPS = con.prepareStatement(queryToUpsert);
                 PreparedStatement markCompletePS = con.prepareStatement("UPDATE Erp_db.enrollments SET status = 'COMPLETED' WHERE enrollment_id = ?")) {


                // For each enrollment, determine which components are present and compute the missing ones
                for (Map.Entry<Long, Double> currTotalsEntry : totals.entrySet()){
                    long enrollmentId = currTotalsEntry.getKey();
                    double total = currTotalsEntry.getValue();
                    long studentId = enrollmentToStudent.getOrDefault(enrollmentId, -1L);

                    // Keeps tracks of the component ids present for the student
                    Set<Long> presentCompIds = new HashSet<>();
                    presentPS.setLong(1, enrollmentId);
                    try (ResultSet rs = presentPS.executeQuery()) {
                        while (rs.next()) presentCompIds.add(rs.getLong("component_id"));
                    }

                    // compute the components ids that have not been computed yet
                    List<String> missingNames = new ArrayList<>();
                    for (Map.Entry<Long, String> comp : compdIdAndNameList.entrySet()) {
                        if (!presentCompIds.contains(comp.getKey())) {
                            missingNames.add(comp.getValue());
                        }
                    }

                    if (!missingNames.isEmpty()){
                        // record skipped student by studentId and missing component names
                        notScoredCompPerStudent.put(studentId, missingNames);
                        continue; // do not upsert this enrollment
                    }

                    // If all components are present them compute the final grade and upsert score
                    String letter = computeLetterGrade(total);

                    upsertPS.setLong(1, enrollmentId);
                    upsertPS.setDouble(2, total);
                    upsertPS.setString(3, letter);
                    upsertPS.addBatch();

                    markCompletePS.setLong(1, enrollmentId);
                    markCompletePS.addBatch();

                    count++;

                    if (count % batchSize == 0) {
                        upsertPS.executeBatch();
                        markCompletePS.executeBatch();
                    }
                }

                if (count % batchSize != 0) {
                    upsertPS.executeBatch();
                    markCompletePS.executeBatch();
                }
            }
            con.commit();

            //Return message to the instructor listing student_id and their missing component names
            if (!notScoredCompPerStudent.isEmpty()){
                StringBuilder sb = new StringBuilder();
                sb.append("Score NOT computed for students (missing component scores):\n");
                for (Map.Entry<Long, List<String>> kv : notScoredCompPerStudent.entrySet()){
                    sb.append(" student_id=").append(kv.getKey()).append(" -> missing: ").append(kv.getValue()).append("\n");
                }
                String msg = sb.toString();
                setError(msg);
                LOGGER.warning(msg);
            }
            con.setAutoCommit(originalAutoSetting);
            return true;

        } catch (SQLException ex) {
            String err = "DB error: " + ex.getMessage();
            setError(err);
            LOGGER.log(Level.SEVERE, "DB error computing final grades for section " + sectionId, ex);
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception ignore) {}

                try {
                    con.setAutoCommit(originalAutoSetting);
                } catch (Exception ignore) {}
            }
            return false;
        }
    }

    // brute the letter grade based on the score
    private static String computeLetterGrade(double total){
        if (Double.isNaN(total)) return "NA";
        if (total >= 95.0) return "A+";
        if (total >= 88.0) return "A";
        if (total >= 80.0) return "A-";
        if (total >= 72.0) return "B";
        if (total >= 62.0) return "C";
        if (total >= 48.0) return "D";
        return "F";
    }


    public static boolean exportGradesCsvForSection(int sectionId, File out) {
        lastError = "";

        // Check DB to see if any enrolled enrollment lacks a final_grades entry
        String checkMissingSql = """
            SELECT e.enrollment_id, e.student_id
            FROM Erp_db.enrollments e
            LEFT JOIN Erp_db.final_grades fg ON fg.enrollment_id = e.enrollment_id
            WHERE e.section_id = ? AND e.status = 'ENROLLED' AND fg.enrollment_id IS NULL
            """;

        // Query to fetch final grade rows for CSV
        String fetchGradesSql = """
            SELECT e.enrollment_id, e.student_id, s.name AS student_name, fg.final_marks, fg.final_grade
            FROM Erp_db.enrollments e
            JOIN Erp_db.final_grades fg ON fg.enrollment_id = e.enrollment_id
            LEFT JOIN Erp_db.students s ON s.student_id = e.student_id
            WHERE e.section_id = ? AND e.status = 'COMPLETED'
            ORDER BY s.name, e.enrollment_id
            """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement checkPs = con.prepareStatement(checkMissingSql)) {

            checkPs.setInt(1, sectionId);
            List<Long> missingEnrollments = new ArrayList<>();
            List<Long> missingStudentIds = new ArrayList<>();
            try (ResultSet rs = checkPs.executeQuery()) {
                while (rs.next()) {
                    missingEnrollments.add(rs.getLong("enrollment_id"));
                    missingStudentIds.add(rs.getLong("student_id"));
                }
            }

            if (!missingEnrollments.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append("Cannot export CSV: Grades have not been computed for all students.\n");
                sb.append("Missing grades for enrollments: ").append(missingEnrollments).append("\n");
                sb.append("Missing student_ids: ").append(missingStudentIds).append("\n");
                sb.append("Run computeFinalGrades(sectionId) after entering missing component scores.");
                setError(sb.toString());
                return false;
            }

            try (PreparedStatement fetchPs = con.prepareStatement(fetchGradesSql)) {
                fetchPs.setInt(1, sectionId);
                try (ResultSet rs = fetchPs.executeQuery()) {

                    // If there are no completed enrollments, return before creating the file.
                    if (!rs.next()) {
                        setError("No completed enrollments found for section " + sectionId + ". Nothing to export.");
                        return false;
                    }

                    File parent = out.getParentFile();
                    if (parent != null && !parent.exists()) {
                        if (!parent.mkdirs()) {
                            LOGGER.warning("Warning: Could not create directories for " + parent.getAbsolutePath());
                        }
                    }
                    try (PrintWriter pw = new PrintWriter(out)) {
                        pw.println("enrollment_id,student_id,student_name,final_marks,final_grade");
                        do {
                            long enrollmentId = rs.getLong("enrollment_id");
                            long studentId = rs.getLong("student_id");
                            String studentName = rs.getString("student_name");
                            double finalMarks = rs.getDouble("final_marks");
                            String finalGrade = rs.getString("final_grade");

                            if (studentName == null) studentName = "";
                            String safeName = studentName.replace("\"", "\"\""); // escape quotes
                            pw.printf("%d,%d,\"%s\",%.3f,%s%n",
                                    enrollmentId, studentId, safeName, finalMarks, finalGrade == null ? "" : finalGrade);
                        } while (rs.next());

                        pw.flush();
                    }
                }
            }
            return true;

        } catch (SQLException ex) {
            String err = "DB error during CSV export: " + ex.getMessage();
            setError(err);
            LOGGER.log(Level.SEVERE, "DB error during CSV export for section " + sectionId, ex);
            return false;
        } catch (Exception ex) {
            String err = "Error writing CSV: " + ex.getMessage();
            setError(err);
            LOGGER.log(Level.SEVERE, "Unexpected error writing CSV for section " + sectionId, ex);
            return false;
        }
    }


}
