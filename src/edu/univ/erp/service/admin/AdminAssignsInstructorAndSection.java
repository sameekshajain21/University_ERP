package edu.univ.erp.service.admin;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.security.IdentifyUser;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// Function to assign add a section and assign instructor to it.
public class AdminAssignsInstructorAndSection {
    private static final Logger LOGGER = Logger.getLogger(AdminAssignsInstructorAndSection.class.getName());
    private static String lastError = "";

    public static String getLastError(){
        return lastError;
    }

    private static void setError(String m) {
        lastError = m;
        LOGGER.warning("Error in creating section and assigning Instructor: " + m);
    }

// helper functions to check validity
    private static String getCourseSemester(Connection con, String courseCode) throws SQLException {
        final String q = "SELECT semester FROM Erp_db.courses WHERE course_code = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(q)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String sem = rs.getString("semester");
                    if (sem != null) return sem.trim();
                }
            }
        }
        return null;
    }

    private static boolean isCoursePresent(Connection con, String courseCode) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM Erp_db.courses WHERE course_code=? LIMIT 1")) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean isInstructorActive(Connection con, int instructorId) throws SQLException {
        // profile row
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM Erp_db.instructors WHERE instructor_id=? LIMIT 1")) {
            ps.setInt(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return true;
            }
        }
        // auth row
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM Auth_db.users_auth WHERE user_id=? AND role='Instructor' AND status='ACTIVE' LIMIT 1")) {
            ps.setInt(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next();
            }
        }
    }

    private static boolean doesSectionExist(Connection con, int sectionId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM Erp_db.sections WHERE section_id=? LIMIT 1")) {
            ps.setInt(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

// main operations

    public static Integer AdminAssignsSecAndInstructor(String courseCode, String sectionLetter, String semester, int year, int capacity, String room, int instructorId){
        lastError ="";

        if(courseCode == null || sectionLetter == null || semester == null || room == null){
            setError("Missing input(s).");
            return null;
        }
        if(courseCode.length()>16){
            setError("Course code must be <= 16 chars.");
            return null;
        }
        if(sectionLetter.length()>1){
            setError("Section letter must be a single letter.");
            return null;
        }
        if(!(semester.equals("Summer")||semester.equals("Monsoon")||semester.equals("Winter"))) {
            setError("Semester must be Summer, Monsoon, or Winter.");
            return null;
        }
        if(year < 2020||year > 2100){
            setError("Year out of range.");
            return null;
        }
        if(capacity <= 0){
            setError("Capacity must be > 0.");
            return null;
        }

        if(instructorId <= 0){
            setError("Instructor id must be > 0.");
            return null;
        }

        if(String.valueOf(instructorId) == null){
            setError("Instructor id cannot left empty");
            return null;
        }

        String code = courseCode.trim().toUpperCase();
        String sec = sectionLetter.trim().toUpperCase();
        String currRoom = room.trim();

        final String insertSection =
                "INSERT INTO Erp_db.sections (course_code, instructor_id, section_letter, semester, year, room, capacity, curr_enrollment_count) " +
                        "VALUES (?,?,?, (?::erp_db.semester_enum), ?,?,?,0)";

        try(Connection con = new DatabaseConnector().getConnection()){
            if (con == null) {
                setError("DB connection failed.");
                return null;
            }
            con.setAutoCommit(false); // begin transaction

            if (!isCoursePresent(con, code)) {
                setError("Course not found: " + code);
                con.rollback();
                return null;
            }

            try {
                String courseSem = getCourseSemester(con, code);
                if (courseSem != null && !courseSem.trim().isEmpty()) {
                    if (!courseSem.trim().equalsIgnoreCase(semester.trim())) {
                        setError("Course " + code + " is offered in '" + courseSem + "' semester; section semester '" + semester + "' does not match.");
                        con.rollback();
                        return null;
                    }
                }
            } catch (SQLException e) {
                setError("Failed to verify course semester: " + e.getMessage());
                con.rollback();
                LOGGER.log(Level.SEVERE, "Failed to verify course semester for " + code, e);
                return null;
            }

            try (PreparedStatement existsPs = con.prepareStatement(
                    "SELECT 1 FROM Erp_db.sections WHERE course_code = ? LIMIT 1")) {
                existsPs.setString(1, code);
                try (ResultSet ers = existsPs.executeQuery()) {
                    if (ers.next()) {
                        setError("A section already exists for course " + code + ". This system allows only one section per course.");
                        con.rollback();
                        return null;
                    }
                }
            }

            if (isInstructorActive(con, instructorId)) {
                setError("Instructor not found or not ACTIVE.");
                con.rollback();
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(insertSection, Statement.RETURN_GENERATED_KEYS)){
                ps.setString(1, code);
                ps.setInt(2, instructorId);
                ps.setString(3, sec);
                ps.setString(4, semester);
                ps.setInt(5, year);
                ps.setString(6, currRoom);
                ps.setInt(7, capacity);

                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int sectionId = keys.getInt(1);
                        con.commit();
                        return sectionId;
                    } else {
                        setError("Section created but no ID returned.");
                        con.rollback();
                        return null;
                    }
                }
            } catch (SQLIntegrityConstraintViolationException dup) {
                setError("Cannot create section: a section for course " + code + " already exists (unique constraint on course_code).");
                con.rollback();
                return null;

            } catch (SQLException e) {
                setError("DB error: " + e.getMessage());
                con.rollback();
                LOGGER.log(Level.SEVERE, "DB error creating section for course " + code, e);
                return null;
            }
        } catch(SQLException e) {
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error assigning section/instructor for course " + courseCode, e);
            return null;
        }
    }
}

