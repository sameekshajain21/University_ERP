package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.service.admin.AdminChangesSettings;
import edu.univ.erp.model.CourseSectionInfo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CourseAdditionFunctions {

    private static final Logger LOGGER = Logger.getLogger(CourseAdditionFunctions.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in Adding Course: " + m);
    }

    /*
   x  The function gives a list of sections with the course of that sections and the instructor info
     If there is no specific year ad semster then it returns all the sections
     If there is a section and year provided then it only returns the sections of that category
     */


    public static List<CourseSectionInfo> viewAvailableCourseSections(String semester, Integer year){
        lastError = "";

        String queryForCourses = """
                            SELECT s.section_id, s.course_code, c.title, c.credits, s.section_letter, s.semester,
                                   s.year, s.capacity, s.curr_enrollment_count, s.instructor_id,
                                   i.name AS instructor_name
                            FROM Erp_db.sections s
                            JOIN Erp_db.courses c ON c.course_code = s.course_code
                            LEFT JOIN Erp_db.instructors i ON i.instructor_id = s.instructor_id
                        """;

        String where = "";
        if (semester != null && year != null) {
            where = " WHERE s.semester = (?::erp_db.semester_enum) AND s.year = ?";
        }

        String order = " ORDER BY c.course_code, s.section_letter, s.year DESC";

        String sql = queryForCourses + where + order;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (semester != null && year != null) {
                ps.setString(1, semester);
                ps.setInt(2, year);
            }

            ResultSet rs = ps.executeQuery();
            List<CourseSectionInfo> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new CourseSectionInfo(
                        rs.getInt("section_id"),
                        rs.getString("course_code"),
                        rs.getString("title"),
                        rs.getString("credits"),
                        rs.getString("semester"),
                        rs.getInt("year"),
                        rs.getString("section_letter"),
                        rs.getInt("capacity"),
                        rs.getInt("curr_enrollment_count"),
                        rs.getInt("instructor_id"),
                        rs.getString("instructor_name")
                ));
            }
            return out;

        } catch (SQLException ex) {
            setError("DB error while listing course sections: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error while listing course sections", ex);
            return new ArrayList<>();
        }
    }


    public static boolean registerStudentInCourse(int studentId, String courseCode) {
        lastError = "";

        // If maintenance mode is on then student cannot apply for courses
        if (AdminChangesSettings.isMaintenanceModeOn()) {
            setError("System is in maintenance mode. Changes are disabled. Cannot register for course.");
            return false;
        }
        // Enforce admin-configured add deadline
        try {
            LocalDateTime addDeadline = AdminChangesSettings.getCourseAddDeadline();
            if (addDeadline != null && LocalDateTime.now().isAfter(addDeadline)) {
                setError("Course add deadline has passed. You cannot add new courses.");
                return false;
            }
        } catch (Exception ex) {
            setError("Failed to read course add deadline: " + ex.getMessage());
            return false;
        }
        if (courseCode == null || courseCode.isBlank()) {
            setError("Course code is required");
            return false;
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = new DatabaseConnector().getConnection();
            con.setAutoCommit(false); // begin transaction

            // Ensure the student exists before attempting enrollment to avoid FK violations
            try (PreparedStatement studentExists = con.prepareStatement(
                    "SELECT 1 FROM Erp_db.students WHERE student_id = ?")) {
                studentExists.setInt(1, studentId);
                try (ResultSet studentRs = studentExists.executeQuery()) {
                    if (!studentRs.next()) {
                        setError("Student profile not found. Please register the student first.");
                        con.rollback();
                        return false;
                    }
                }
            }

            // Check if the student has already enrolled in the course once
            String queryForDuplicateEnrollment = """
                                SELECT 1
                                FROM Erp_db.enrollments e
                                JOIN Erp_db.sections s ON e.section_id = s.section_id
                                WHERE e.student_id = ? AND s.course_code = ? AND e.status = 'ENROLLED'
                                LIMIT 1
                            """;
            try (PreparedStatement duplicate = con.prepareStatement(queryForDuplicateEnrollment)) {
                duplicate.setInt(1, studentId);
                duplicate.setString(2, courseCode);
                try (ResultSet duplicate2 = duplicate.executeQuery()) {
                    if (duplicate2.next()) {
                        setError("Student is already enrolled in a section of this course.");
                        con.rollback();
                        return false;
                    }
                }
            }

            // Check if there are any free seats left in this section
            String findSection = """
                                SELECT section_id, capacity, curr_enrollment_count
                                FROM Erp_db.sections
                                WHERE course_code = ? AND curr_enrollment_count < capacity
                                ORDER BY year DESC, semester DESC, section_letter
                                LIMIT 1
                                FOR UPDATE
                            """;
            ps = con.prepareStatement(findSection);
            ps.setString(1, courseCode);
            rs = ps.executeQuery();

            if (!rs.next()) {
                setError("No seats left for this course's section.");
                con.rollback();
                return false;
            }

            int sectionId = rs.getInt("section_id");
            int capacity = rs.getInt("capacity");
            int curr = rs.getInt("curr_enrollment_count");

            if (curr >= capacity) { // double-check
                setError("Selected section is already full.");
                con.rollback();
                return false;
            }

            // Add the student into enrollments (avoid duplicate key crash)
            String insertEnrollment = """
                INSERT INTO Erp_db.enrollments (section_id, student_id, status)
                VALUES (?, ?, 'ENROLLED')
                ON CONFLICT (student_id, section_id) DO NOTHING
            """;
            int inserted;
            try (PreparedStatement ins = con.prepareStatement(insertEnrollment)) {
                ins.setInt(1, sectionId);
                ins.setInt(2, studentId);
                inserted = ins.executeUpdate();
            }

            // If already present (any status), stop gracefully
            if (inserted == 0) {
                setError("Student already has an enrollment record for this section.");
                con.rollback();
                return false;
            }

            // Update section enrollments count
            String upd = "UPDATE Erp_db.sections SET curr_enrollment_count = curr_enrollment_count + 1 WHERE section_id = ?";
            try (PreparedStatement updPs = con.prepareStatement(upd)) {
                updPs.setInt(1, sectionId);
                int updated = updPs.executeUpdate();
                if (updated != 1) {
                    setError("Failed to update section enrollment count.");
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            return true;

        } catch (SQLException ex) {
            try { if (con != null) con.rollback(); } catch (Exception ignore) {}
            setError("DB error during registration: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error registering student " + studentId + " for course " + courseCode, ex);
            return false;
        } finally {
            try{
                if (rs != null) {
                    rs.close();
                }
            } catch (Exception ignore) {}
            try{
                if (ps != null)
                    ps.close();
            } catch (Exception ignore) {}
            try{
                if (con != null)
                    con.setAutoCommit(true);
            } catch (Exception ignore) {}
            try{
                if (con != null)
                    con.close();
            }
            catch (Exception ignore) {}
        }
    }
}
