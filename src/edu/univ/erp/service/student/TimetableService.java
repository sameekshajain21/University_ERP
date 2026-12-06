package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.model.ClassTiming;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TimetableService {

    public static List<Integer> getSectionsForStudent(int studentUserId) throws SQLException {
        List<Integer> out = new ArrayList<>();
        String q = "SELECT section_id FROM Erp_db.enrollments  WHERE student_id = ?";
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setInt(1, studentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getInt("section_id"));
            }
        }
        return out;
    }

    public static List<ClassTiming> getTimingsForSection(int sectionId) throws SQLException {
        List<ClassTiming> out = new ArrayList<>();
        String q = """
                SELECT st.section_id, st.day, st.start_time, st.end_time, s.course_code, st.room, st.class_type
                FROM Erp_db.section_timings st
                JOIN Erp_db.sections s ON st.section_id = s.section_id
                WHERE st.section_id = ?
                """;
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setInt(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Time t1 = rs.getTime("start_time");
                    Time t2 = rs.getTime("end_time");
                    LocalTime start = t1 == null ? null : t1.toLocalTime();
                    LocalTime end = t2 == null ? null : t2.toLocalTime();
                    out.add(new ClassTiming(
                            rs.getInt("section_id"),
                            rs.getString("day"),
                            start,
                            end,
                            rs.getString("course_code"),
                            rs.getString("room"),
                            rs.getString("class_type")
                    ));
                }
            }
        }
        return out;
    }

    public static List<ClassTiming> getTimingsForStudent(int studentUserId) throws SQLException {
        List<ClassTiming> all = new ArrayList<>();
        List<Integer> sections = getSectionsForStudent(studentUserId);
        for (Integer sec : sections) {
            all.addAll(getTimingsForSection(sec));
        }
        return all;
    }
}
