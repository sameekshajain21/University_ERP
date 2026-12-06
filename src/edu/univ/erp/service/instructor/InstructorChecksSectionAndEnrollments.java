package edu.univ.erp.service.instructor;

import edu.univ.erp.model.*;
import edu.univ.erp.infrastructure.DatabaseConnector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstructorChecksSectionAndEnrollments{
    public static List<CourseSectionInfo> mySections(int instructorId, String semester, int year) throws SQLException {
        String sql = """
            SELECT s.section_id, s.course_code, c.title, c.credits, s.section_letter,
                   s.semester, s.year, s.capacity, s.curr_enrollment_count,
                   s.instructor_id,
                   COALESCE(i.name, NULL) AS instructor_name
            FROM Erp_db.sections s
            JOIN Erp_db.courses c ON c.course_code = s.course_code
            LEFT JOIN Erp_db.instructors i ON i.instructor_id = s.instructor_id
            WHERE s.instructor_id = ? AND s.semester = (?::erp_db.semester_enum) AND s.year = ?
            ORDER BY s.course_code, s.section_letter
        """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, instructorId);
            ps.setString(2, semester);
            ps.setInt(3, year);

            try (ResultSet rs = ps.executeQuery()) {
                List<CourseSectionInfo> out = new ArrayList<>();
                while (rs.next()) {
                    int sectionId = rs.getInt("section_id");
                    String courseCode = rs.getString("course_code");
                    String title = rs.getString("title");
                    String credits = rs.getString("credits");
                    String sectionLetter = rs.getString("section_letter");
                    String sem = rs.getString("semester");
                    int yr = rs.getInt("year");
                    int capacity = rs.getInt("capacity");
                    int currEnrollment = rs.getInt("curr_enrollment_count");
                    int instrId = rs.getInt("instructor_id");
                    Integer instructorIdObj = rs.wasNull() ? null : Integer.valueOf(instrId);
                    String instructorName = rs.getString("instructor_name");

                    CourseSectionInfo info = new CourseSectionInfo(sectionId, courseCode, title, credits, sem,
                            yr, sectionLetter, capacity, currEnrollment, instructorIdObj, instructorName);
                    out.add(info);
                }
                return out;
            }
        }
    }
    // Used to see the enrollments in a particular section of the current instructor.
    public static List<Student> studentsInSection(int sectionId) throws SQLException{
        String sql = """ 
                        SELECT e.enrollment_id, st.student_id, st.name, st.program, st.current_semester
                        FROM Erp_db.enrollments e
                        JOIN Erp_db.students st ON st.student_id = e.student_id
                        WHERE e.section_id = ? AND e.status = 'ENROLLED'
                        ORDER BY st.name
                     """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();

            List<Student> list = new ArrayList<>();
            while (rs.next()){
                list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("program"),
                        rs.getInt("current_semester"),
                        rs.getInt("enrollment_id")
                ));
            }
            return list;
        }
    }
    // Function to check if the section that the instructor was trying to access is theirs or not
    public static boolean isInstructorOfSection(int instructorId, int sectionId) throws SQLException{
        String sql = "SELECT 1 FROM Erp_db.sections WHERE section_id = ? AND instructor_id = ? LIMIT 1";
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){
            ps.setInt(1, sectionId);
            ps.setInt(2, instructorId);
            try (ResultSet rs = ps.executeQuery()){
                return rs.next();
            }
        }
    }


}

