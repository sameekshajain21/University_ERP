package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.model.CourseSectionInfo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// Function for student to check the courses they have enrolled for
public class StudentChecksCourses {
    private static final Logger LOGGER = Logger.getLogger(StudentChecksCourses.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in getting registered courses: " + m);
    }

   //The function returns a list of all the sections for which the student with the given ID is enrolled
    public static List<CourseSectionInfo> getEnrolledSections(int studentId) {
        lastError = "";
        String sql = """
                        SELECT s.section_id, s.course_code, c.title, c.credits, s.section_letter,
                               s.semester, s.year, s.capacity, s.curr_enrollment_count, s.instructor_id,
                               i.name AS instructor_name
                        FROM Erp_db.enrollments e
                        JOIN Erp_db.sections s ON s.section_id = e.section_id
                        JOIN Erp_db.courses c ON c.course_code = s.course_code
                        LEFT JOIN Erp_db.instructors i ON i.instructor_id = s.instructor_id
                        WHERE e.student_id = ? AND e.status = 'ENROLLED'
                        ORDER BY s.year DESC, s.semester DESC, s.course_code, s.section_letter
                    """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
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
            }
        } catch (SQLException ex) {
            setError("DB error while fetching enrolled sections: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error fetching enrolled sections for student " + studentId, ex);
            return new ArrayList<>();
        }
    }

    // Returns enrolled sections for a specific semester and year
    public static List<CourseSectionInfo> getEnrolledSectionsByYearAndSemester(int studentId, int year, String semester) {
        lastError = "";
        if (semester == null || semester.isBlank()) {
            setError("Semester is required.");
            return new ArrayList<>();
        }

        // Normalize to match enum values
        String semNorm = semester.trim();
        if (!(semNorm.equals("Summer") || semNorm.equals("Monsoon") || semNorm.equals("Winter"))) {
            setError("Invalid semester. Allowed: Summer, Monsoon, Winter.");
            return new ArrayList<>();
        }

        String sql = """
                        SELECT s.section_id, s.course_code, c.title, c.credits, s.section_letter,
                               s.semester, s.year, s.capacity, s.curr_enrollment_count, s.instructor_id,
                               i.name AS instructor_name
                        FROM Erp_db.enrollments e
                        JOIN Erp_db.sections s ON s.section_id = e.section_id
                        JOIN Erp_db.courses c ON c.course_code = s.course_code
                        LEFT JOIN Erp_db.instructors i ON i.instructor_id = s.instructor_id
                        WHERE e.student_id = ? AND e.status = 'ENROLLED'
                          AND s.year = ?
                          AND s.semester = (?::erp_db.semester_enum)
                        ORDER BY s.year DESC, s.semester DESC, s.course_code, s.section_letter
                    """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, year);
            ps.setString(3, semNorm);
            try (ResultSet rs = ps.executeQuery()) {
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
            }
        } catch (SQLException ex) {
            setError("DB error while fetching enrolled sections: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error fetching enrolled sections for student " + studentId +
                    " year " + year + " sem " + semNorm, ex);
            return new ArrayList<>();
        }
    }
}
