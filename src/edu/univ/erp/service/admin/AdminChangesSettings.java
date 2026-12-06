package edu.univ.erp.service.admin;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.model.AddOperationResult;
import edu.univ.erp.security.PasswordHashing;
import edu.univ.erp.controller.AdminController;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminChangesSettings{
    private static final Logger LOGGER = Logger.getLogger(AdminChangesSettings.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in changing settings: " + m);
    }

    // This is the format to store the deadlines
    public static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // The function with query to set the database
    public static boolean setSettingInDatabase(String key, String value){
        lastError = "";
        if (key == null || key.isBlank()){
            setError("Key required");
            return false;
        }
        if (value == null || value.isBlank()){
            setError("Value required");
            return false;
        }


        String sql = "INSERT INTO Erp_db.settings (setting, value) VALUES (?, ?) " +
                "ON CONFLICT (setting) DO UPDATE SET value = EXCLUDED.value";
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error setting key " + key, ex);
            return false;
        }
    }

    // The function to get setting from the database
    public static String getSettingFromDatabase(String key){
        lastError = "";
        if (key == null || key.isBlank()){
            setError("Key required");
            return null;
        }
        String sql = "SELECT value FROM Erp_db.settings WHERE setting = ? LIMIT 1";
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getString(1);
                else
                    return null;
            }
        }catch(SQLException ex){
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error fetching key " + key, ex);
            return null;
        }
    }

    // Function to set the current semester by the admin
    public static boolean setCurrentSemester(String semester){
        lastError = "";
        if (semester == null){
            setError("Semester required");
            return false; }
        semester = semester.trim();
        if (!(semester.equals("Summer") || semester.equals("Monsoon") || semester.equals("Winter"))){
            setError("Invalid semester. Allowed: Summer, Monsoon, Winter.");
            return false;
        }
        return setSettingInDatabase("curr_semester", semester);
    }

    // Function to get the current semester
    public static String getCurrentSemester(){
        return getSettingFromDatabase("curr_semester");
    }

    // Function to set the add course deadline
    public static boolean setCourseAddDeadline(LocalDateTime dt){
        lastError = "";
        if (dt == null){
            setError("Datetime required");
            return false; }
        String s = dt.format(DT_FORMAT);
        return setSettingInDatabase("course_add_deadline", s);
    }

    // Function to get the add course deadline
    public static LocalDateTime getCourseAddDeadline(){
        String s = getSettingFromDatabase("course_add_deadline");
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDateTime.parse(s, DT_FORMAT);
        } catch (DateTimeParseException ex) {
            setError("Invalid stored add-deadline format: " + s);
            return null;
        }
    }

    // Function to set the drop course deadline
    public static boolean setCourseDropDeadline(LocalDateTime dt){
        lastError = "";
        if (dt == null){
            setError("Datetime required");
            return false; }
        String s = dt.format(DT_FORMAT);
        return setSettingInDatabase("course_drop_deadline", s);
    }

    // Function to get the drop course deadline
    public static LocalDateTime getCourseDropDeadline(){
        String s = getSettingFromDatabase("course_drop_deadline");
        if (s == null || s.isBlank())
            return null;
        try {
            return LocalDateTime.parse(s, DT_FORMAT);
        } catch (DateTimeParseException ex) {
            setError("Invalid stored drop-deadline format: " + s);
            return null;
        }

    }

    // Function to check if the user is admin, and if is, then change maintenance
    public static AddOperationResult verifyAdminAndSetMaintenance(int adminUserId, boolean on, String plainPassword) {
        lastError = "";
        String getAuthQ = "SELECT password_hash, role, status FROM Auth_db.users_auth WHERE user_id = ? LIMIT 1";
        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null) return new AddOperationResult(false, "DB connection failed.");
            // read auth row
            String hashed = null;
            String role = null;
            String status = null;
            try (PreparedStatement ps = con.prepareStatement(getAuthQ)) {
                ps.setInt(1, adminUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        hashed = rs.getString("password_hash");
                        role = rs.getString("role");
                        status = rs.getString("status");
                    } else {
                        return new AddOperationResult(false, "Admin user not found.");
                    }
                }
            }

            if (!"Admin".equalsIgnoreCase(role)) {
                return new AddOperationResult(false, "Only Admin accounts can change settings.");
            }
            if (!"ACTIVE".equalsIgnoreCase(status)) {
                return new AddOperationResult(false, "Admin account not active.");
            }
            if (hashed == null || hashed.isEmpty()) {
                return new AddOperationResult(false, "No password set for admin.");
            }

            // verify if the password entered by the admin is correct or not
            boolean ok = PasswordHashing.checkPassword(plainPassword, hashed);
            if (!ok) {
                return new AddOperationResult(false, "Password incorrect.");
            }

            // if the password is correct them settings for maintainence can be changed
            try {
                con.setAutoCommit(false);
                boolean updated = setSettingInDatabase("Maintenance Mode", on ? "ON" : "OFF");
                if (!updated) {
                    con.rollback();
                    return new AddOperationResult(false, "Failed to update setting.");
                }
                con.commit();
                return new AddOperationResult(true, "Setting updated to " + (on ? "ON" : "OFF"));
            } catch (SQLException ex) {
                try {
                    con.rollback();
                } catch (Exception ignore) {
                }
                LOGGER.log(Level.SEVERE, "DB error updating maintenance setting for admin " + adminUserId, ex);
                return new AddOperationResult(false, "DB error updating setting: " + ex.getMessage());
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (Exception ignore) {
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "DB error verifying admin and setting maintenance for admin " + adminUserId, ex);
            return new AddOperationResult(false, "DB error: " + ex.getMessage());
        }
    }

    public static boolean isMaintenanceModeOn() {
        String v = getSettingFromDatabase("Maintenance Mode");
        return v != null && v.equalsIgnoreCase("ON");
    }
}
