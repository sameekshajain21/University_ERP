package edu.univ.erp.service.admin;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.security.IdentifyUser;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminRegistersInstructor{
    private static final Logger LOGGER = Logger.getLogger(AdminRegistersInstructor.class.getName());
    private static String lastError = "";
    public static String getLastError() { return lastError; }
    private static void setError(String m) { lastError = m; LOGGER.warning("Error while registering Instructor: " + m); }


    public static boolean adminRegistersInstructor(int newInstructorId, String username, String plainPassword,
                                                   String name, String department, String position) {
        lastError = "";

        // Check if inputs by the admin are correct ot not for the Instructor
        if(String.valueOf(newInstructorId).isEmpty()){
            setError("Instructor id cannot be empty");
            return false;
        }
        if(newInstructorId < 100 || newInstructorId > 999) {
            setError("Instructor id must be a 3 digit number.");
            return false;
        }
        if (username == null || username.isBlank()){
            setError("Username is required.");
            return false;
        }
        if (plainPassword == null || plainPassword.isBlank()){
            setError("Password is required.");
            return false;
        }
        if (name == null || name.isBlank()){
            setError("Instructor name is required.");
            return false;
        }
        if (department == null || department.isBlank()){
            setError("Department is required.");
            return false;
        }
        if (position == null || position.isBlank()){
            setError("Position is required.");
            return false;
        }

        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));

        final String insertAuth = "INSERT INTO Auth_db.users_auth (user_id, username, role, password_hash, status) " +
                                    "VALUES (?, ?, 'Instructor', ?, 'ACTIVE')";

        final String insertErp = "INSERT INTO Erp_db.instructors (instructor_id, name, department, position) " +
                                    "VALUES (?, ?, ?, ?)";

        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null){
                setError("DB connection failed.");
                return false;
            }

            con.setAutoCommit(false);

            // Adding instructor to Auth Db
            try (PreparedStatement ps1 = con.prepareStatement(insertAuth)) {
                ps1.setInt(1, newInstructorId);
                ps1.setString(2, username.trim());
                ps1.setString(3, hash);
                ps1.executeUpdate();
            }

            // Adding instructor to Erp Db
            try (PreparedStatement ps2 = con.prepareStatement(insertErp)) {
                ps2.setInt(1, newInstructorId);
                ps2.setString(2, name.trim());
                ps2.setString(3, department.trim());
                ps2.setString(4, position.trim());
                ps2.executeUpdate();
            }

            con.commit();
            LOGGER.info("Registered Instructor: " + newInstructorId + " (" + name + ")");
            return true;

        } catch (SQLIntegrityConstraintViolationException same) {
            // Error that tells that another user with same id or username is present
            setError("Duplicate found: user_id/username or instructor profile already exists.");
            return false;
        } catch (SQLException e) {
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error registering instructor " + newInstructorId, e);
            return false;
        }
    }
}
