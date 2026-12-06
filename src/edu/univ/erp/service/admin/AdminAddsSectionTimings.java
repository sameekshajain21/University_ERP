package edu.univ.erp.service.admin;

import edu.univ.erp.infrastructure.DatabaseConnector;

import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// The function allows admin to add timings for a particular class of a section. It gives error if there are any errors.

public class AdminAddsSectionTimings extends javax.swing.JFrame {
    private static final Logger LOGGER = Logger.getLogger(AdminAddsSectionTimings.class.getName());
    private static String lastError = "";
    public static String getLastError(){ return lastError; }
    private static void setError(String m){ lastError = m; LOGGER.warning("Error in timing addition operation: " + m); }

    // Represents ome row of the section_timings table. This table stores the timings of every class that is registered.
    public static class TimingRow{
        public final long classId;
        public final int sectionId;
        public final String courseCode;
        public final String day;
        public final String room;
        public final String startTime; // This is of the format HH:mm
        public final String endTime;
        public final String classType;

        public TimingRow(long classId, int sectionId, String courseCode, String day, String room,
                         String startTime, String endTime, String classType){
            this.classId = classId; this.sectionId = sectionId; this.courseCode = courseCode;
            this.day = day; this.room = room; this.startTime = startTime;
            this.endTime = endTime; this.classType = classType;
        }
    }

    // It returns the section id, as the admin only inputs the course code not the section id
    private static Integer findSectionIdByCourseCode(Connection con, String courseCode) throws SQLException{
        final String q = "SELECT section_id FROM Erp_db.sections WHERE course_code = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(q)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next())
                    return rs.getInt("section_id");
            }
        }
        return null;
    }

    // Validates the input by the admin. Returns false if any detail is missing or invalid, or adds the new timing row if everything is correct
    public static boolean addTimingByCourseCode(String courseCode, String day,
                                                String startTime, String endTime,
                                                String room, String classType) {
        lastError = "";

        if (courseCode == null || courseCode.isBlank()){
            setError("courseCode required.");
            return false;
        }

        if (day == null || day.isBlank()){
            setError("day required.");
            return false;
        }

        // List of valid days
        String[] validDays = {"Monday","Tuesday","Wednesday","Thursday","Friday"};

        boolean validDay = false;
        String dayNormalized = null;

        for (String currDay : validDays) {
            if (currDay.equalsIgnoreCase(day.trim())){
                validDay = true;
                dayNormalized = currDay; // store canonical value matching enum casing
                break;
            }
        }

        // Checks if the day is valid
        if (!validDay){
            setError("Invalid day. Use one of Monday, Tuesday, Wednesday, Thursday, Friday");
            return false;
        }
        dayNormalized = dayNormalized == null ? day.trim() : dayNormalized;

        // Checks if time has the correct format
        LocalTime startT, endT;
        try {
            startT = LocalTime.parse(startTime);
            endT = LocalTime.parse(endTime);
        } catch (DateTimeParseException ex) {
            setError("Invalid time format. Use HH:mm or HH:mm:ss.");
            return false;
        }

        // checks that end time must be after start time
        if (!endT.isAfter(startT)){
            setError("End Time must be after Start Time.");
            return false;
        }

        final String queryToInsert = """
        INSERT INTO Erp_db.section_timings (section_id, day, room, start_time, end_time, class_type)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null){
                setError("DB connection failed.");
                return false;
            }
            con.setAutoCommit(false);

            Integer sectionId = findSectionIdByCourseCode(con, courseCode.trim().toUpperCase());

            if (sectionId == null){
                setError("No section found for course code: " + courseCode);
                con.rollback();
                return false;
            }

            // 1) Check room overlap (existing)
            try (PreparedStatement checkOverlap = con.prepareStatement(
                    """
                    SELECT 1 FROM Erp_db.section_timings
                    WHERE room = ?
                      AND day = (?::erp_db.day_enum)
                      AND ((start_time < ? AND end_time > ?) OR (start_time >= ? AND start_time < ?))
                    LIMIT 1
                    """
            )){
                checkOverlap.setString(1, room);
                checkOverlap.setString(2, dayNormalized);
                checkOverlap.setString(3, endTime);
                checkOverlap.setString(4, startTime);
                checkOverlap.setString(5, startTime);
                checkOverlap.setString(6, endTime);
                try (ResultSet rs = checkOverlap.executeQuery()) {
                    if (rs.next()) {
                        setError("Time overlap detected in room " + room + " on " + day + ". Choose a different time or room.");
                        con.rollback();
                        return false;
                    }
                }
            }

            // 2) NEW CHECK: Prevent another class of the SAME COURSE (same course_code) from overlapping
            try (PreparedStatement checkSameCourse = con.prepareStatement(
                    """
                    SELECT 1
                    FROM Erp_db.section_timings st
                    JOIN Erp_db.sections s ON st.section_id = s.section_id
                    WHERE s.course_code = ? AND st.day = (?::erp_db.day_enum)
                      AND ((st.start_time < ? AND st.end_time > ?) OR (st.start_time >= ? AND st.start_time < ?))
                    LIMIT 1
                    """
            )) {
                checkSameCourse.setString(1, courseCode.trim().toUpperCase());
                checkSameCourse.setString(2, dayNormalized);
                checkSameCourse.setString(3, endTime);
                checkSameCourse.setString(4, startTime);
                checkSameCourse.setString(5, startTime);
                checkSameCourse.setString(6, endTime);
                try (ResultSet rs2 = checkSameCourse.executeQuery()) {
                    if (rs2.next()) {
                        setError("Another class for course " + courseCode.trim().toUpperCase() + " already exists at an overlapping time on " + day + ".");
                        con.rollback();
                        return false;
                    }
                }
            }

            // proceed to insert
            try (PreparedStatement ps = con.prepareStatement(queryToInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, sectionId);
                ps.setString(2, dayNormalized);
                ps.setString(3, room);
                ps.setString(4, startTime);
                ps.setString(5, endTime);
                ps.setString(6, classType);
                int updated = ps.executeUpdate();
                if (updated != 1) {
                    setError("Insert failed.");
                    con.rollback();
                    return false;
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        con.commit();
                        return true;
                    }
                }
            }
            con.rollback();
            setError("Insert failed (no key).");
            return false;

        } catch (SQLException ex) {
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error adding timing for course " + courseCode, ex);
            return false;
        }
    }

    // Returns all the classes of a given course. (Tuts/Labs/Lectures)
    public static List<TimingRow> listTimingsByCourseCode(String courseCode){
        lastError = "";
        List<TimingRow> out = new ArrayList<>();
        final String queryForListing = """
            SELECT st.class_id,
                   st.section_id,
                   s.course_code,
                   st.day,
                   st.room,
                   TO_CHAR(st.start_time, 'HH24:MI') AS start_time,
                   TO_CHAR(st.end_time, 'HH24:MI') AS end_time,
                   st.class_type
            FROM Erp_db.section_timings st
            JOIN Erp_db.sections s ON st.section_id = s.section_id
            WHERE s.course_code = ?
            ORDER BY ARRAY_POSITION(ARRAY['Monday','Tuesday','Wednesday','Thursday','Friday'], st.day), st.start_time
            """;
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(queryForListing)) {
            ps.setString(1, courseCode.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TimingRow(
                            rs.getLong("class_id"),
                            rs.getInt("section_id"),
                            rs.getString("course_code"),
                            rs.getString("day"),
                            rs.getString("room"),
                            rs.getString("start_time"),
                            rs.getString("end_time"),
                            rs.getString("class_type")
                    ));
                }
                return out;
            }
        } catch (SQLException ex) {
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error listing timings for course " + courseCode, ex);
            return out;
        }
    }
}
