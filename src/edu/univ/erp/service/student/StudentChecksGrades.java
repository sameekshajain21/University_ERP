package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.model.StudentComponentScore;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// All the grade related function are in this class
public class StudentChecksGrades {

    private static final Logger LOGGER = Logger.getLogger(StudentChecksGrades.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError; }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in Checking Grades operation:  " + m);
    }

    // Given the student ID, the enrollment ID is extracted from the database
    public static Long findEnrollmentId(int studentId, int sectionId) {
        lastError = "";
        String q = "SELECT enrollment_id FROM Erp_db.enrollments WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED' LIMIT 1";
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            if (con == null) { setError("DB connection failed."); return null; }
            ps.setInt(1, studentId);
            ps.setInt(2, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("enrollment_id");
            }
        } catch (SQLException ex) {
            setError("DB error finding enrollment: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error finding enrollment for student " + studentId + " section " + sectionId, ex);
        }
        return null;
    }

    // Functionreturns the final marks and grades for a given student
    public static FinalGradeRow getFinalGradeForEnrollment(long enrollmentId) {
        lastError = "";
        String q = "SELECT final_marks, final_grade FROM Erp_db.final_grades WHERE enrollment_id = ? LIMIT 1";
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            if (con == null){
                setError("DB connection failed.");
                return null;
            }
            ps.setLong(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    Double marks = rs.getDouble("final_marks");
                    if (rs.wasNull()) marks = null;
                    return new FinalGradeRow(marks, rs.getString("final_grade"));
                }
            }
        } catch (SQLException ex) {
            setError("DB error reading final grade: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error reading final grade for enrollment " + enrollmentId, ex);
        }
        return null;
    }

    public static class FinalGradeRow {
        public final Double finalMarks;
        public final String finalGrade;
        public FinalGradeRow(Double finalMarks, String finalGrade) {
            this.finalMarks = finalMarks; this.finalGrade = finalGrade;
        }
    }

    // Computes the sgpa and cgpa for a given student ang gives null if the final scores have not been computed yet by the instructor
    public static Double computeSGPA(int studentId) {
        lastError = "";
        String q = """
            SELECT fg.final_marks
            FROM Erp_db.final_grades fg
            JOIN Erp_db.enrollments e ON e.enrollment_id = fg.enrollment_id
            WHERE e.student_id = ? AND e.status = 'COMPLETED' AND fg.final_marks IS NOT NULL
        """;
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            if (con == null) { setError("DB connection failed."); return null; }
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                double sum = 0.0;
                int count = 0;
                while (rs.next()) {
                    double m = rs.getDouble("final_marks");
                    sum += m;
                    count++;
                }
                if (count == 0) {
                    setError("No final grades computed yet.");
                    return null;
                }
                double avg = sum / count;
                return avg / 10.0;
            }
        } catch (SQLException ex) {
            setError("DB error computing SGPA: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error computing SGPA for student " + studentId, ex);
            return null;
        }
    }
}
