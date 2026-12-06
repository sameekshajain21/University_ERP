package edu.univ.erp.service.admin;

import edu.univ.erp.infrastructure.DatabaseConnector;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// Admin adds courses into the courses table in erp db

public class AdminAddsCourse{
    private static final Logger LOGGER = Logger.getLogger(AdminAddsCourse.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }

    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in adding Course: " + m);
    }

    public static boolean adminAddsCourse(String courseCode, String title,
                                          String credits, String semester, String department) {
        lastError = "";

        // Validations done to make sure the fields are not empty
        if(courseCode == null || courseCode.isBlank()){
            setError("Course code is a required field.");
            return false;
        }
        if(courseCode.length() > 16){
            setError("Course code must be <= 16 characters.");
            return false;
        }
        if(title == null || title.isBlank()){
            setError("Title is a required field.");
            return false;
        }
        if(title.length() > 80){
            setError("Title must be <= 80 characters.");
            return false;
        }
        if(credits == null || !(credits.equals("1") || credits.equals("2") || credits.equals("4"))){
            setError("Credits must be one of: 1, 2, or 4.");
            return false;
        }
        if (semester == null || semester.isBlank()){
            setError("Semester is required.");
            return false;
        }

        if (!(semester.equals("Summer") || semester.equals("Monsoon") || semester.equals("Winter"))) {
            setError("Semester must be one of: Summer, Monsoon, Winter.");
            return false;
        }
        if (department == null || department.isBlank()){
            setError("Department is required.");
            return false;
        }

        String code = courseCode.trim().toUpperCase();
        String ttl  = title.trim();
        String sem = semester.trim();
        String dept = department.trim();

        // insertion of courses into the database by the admin
        final String sql = "INSERT INTO Erp_db.courses (course_code, title, credits, semester, department) " +
                "VALUES (?, ?, ?, (?::erp_db.semester_enum), ?)";

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, ttl);
            ps.setInt(3, Integer.parseInt(credits));
            ps.setString(4, sem);
            ps.setString(5, dept);
            ps.executeUpdate();
            return true;

        } catch (SQLIntegrityConstraintViolationException same) {
            setError("Course already exists: " + code);
            return false;
        } catch (SQLException e) {
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error while adding course " + code, e);
            return false;
        }
    }
}
