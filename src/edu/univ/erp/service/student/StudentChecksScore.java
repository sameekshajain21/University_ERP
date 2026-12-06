package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.model.StudentComponentScore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// Contains the function for checking the scores
public class StudentChecksScore {
    private static final Logger LOGGER = Logger.getLogger(StudentChecksScore.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error is checking score: " + m); }

    // The function returns a list if all the components along with the scores for their courses. Null is returned if the student is nt registered in any course
    public static List<StudentComponentScore> getScoresForStudentInSection(int studentId, int sectionId) {
        lastError = "";

        String findEnrollmentSql = "SELECT enrollment_id FROM Erp_db.enrollments WHERE student_id=? AND section_id=? AND status='ENROLLED' LIMIT 1";
        String sql = """
                        SELECT ac.component_id, ac.name AS component_name, ac.component_weight,
                               sc.score, e.enrollment_id
                        FROM Erp_db.assessment_components ac
                        LEFT JOIN Erp_db.assessment_scores sc
                            ON sc.component_id = ac.component_id
                            AND sc.enrollment_id = ?
                        JOIN Erp_db.sections s ON s.section_id = ac.section_id
                        JOIN Erp_db.enrollments e ON e.section_id = s.section_id AND e.student_id = ?
                        WHERE ac.section_id = ?
                        ORDER BY ac.component_id
                    """;

        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null) {
                setError("DB connection failed.");
                return new ArrayList<>();
            }

            // Finding the enrollment id for a given course
            Integer enrollmentId = null;
            try (PreparedStatement ps = con.prepareStatement(findEnrollmentSql)) {
                ps.setInt(1, studentId);
                ps.setInt(2, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) enrollmentId = rs.getInt("enrollment_id");
                    else {
                        return new ArrayList<>();
                    }
                }
            }

            //  Get the components and the score using the enrollment id
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, enrollmentId.longValue());
                ps.setInt(2, studentId);
                ps.setInt(3, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    List<StudentComponentScore> out = new ArrayList<>();
                    while (rs.next()) {
                        long compId = rs.getLong("component_id");
                        String compName = rs.getString("component_name");
                        double compWt = rs.getDouble("component_weight");
                        Double sc = null;
                        double tmp = rs.getDouble("score");
                        if (!rs.wasNull()) sc = tmp;
                        long enrIdFromRow = rs.getLong("enrollment_id");
                        out.add(new StudentComponentScore(enrIdFromRow, compId, compName, compWt, sc));
                    }
                    return out;
                }
            }
        } catch (SQLException ex) {
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error fetching scores for student " + studentId + " in section " + sectionId, ex);
            return new ArrayList<>();
        }
    }
}
