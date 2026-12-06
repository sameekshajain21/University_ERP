package edu.univ.erp.service.admin;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.security.IdentifyUser;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// Function to register admins
public class AdminRegistersAdmin{
    private static final Logger LOGGER = Logger.getLogger(AdminRegistersAdmin.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in registering Admin: " + m);
    }

    public static boolean adminRegistersAdmin(int adminId, String username, String plainPassword,
                                              String name, String office, String position) {
        lastError = "";

        // checking if the inputs are correct
        String adminIdCheck = String.valueOf(adminId);

        if(adminIdCheck.length() != 5){
            setError("Admin Id must be 5 digits (YY-XXX).");
            return false;
        }
        if (username == null || username.isBlank()){
            setError("Username is a required field.");
            return false;
        }
        if (plainPassword == null || plainPassword.isBlank()){
            setError("Password is a required field.");
            return false;
        }
        if (name == null || name.isBlank()){
            setError("Admin name is a required field.");
            return false;
        }
        if (office == null || office.isBlank()){
            setError("Office is a required field.");
            return false;
        }
        if (position == null || position.isBlank()){
            setError("Position is a required field.");
            return false;
        }

        String currUname = username.trim();
        String currName = name.trim();
        String currOffice = office.trim();
        String currPosition =  position.trim();
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));

        final String insertAuth = "INSERT INTO Auth_db.users_auth (user_id, username, role, password_hash, status) " +
                                    "VALUES (?, ?, 'Admin', ?, 'ACTIVE')";

        final String insertErp = "INSERT INTO Erp_db.admins (admin_id, name, office, position) " +
                                "VALUES (?, ?, ?, ?)";

        try (Connection con = new DatabaseConnector().getConnection()){
            if(con == null){
                setError("DB connection failed.");
                return false;
            }
            con.setAutoCommit(false);

            // Addition of admin to the auth database
            try (PreparedStatement ps1 = con.prepareStatement(insertAuth)){
                ps1.setInt(1, adminId);
                ps1.setString(2, currUname);
                ps1.setString(3, hash);
                ps1.executeUpdate();
            }

            // Addition of admin to the erp database
            try (PreparedStatement ps2 = con.prepareStatement(insertErp)){
                ps2.setInt(1, adminId);
                ps2.setString(2, currName);
                ps2.setString(3, currOffice);
                ps2.setString(4, currPosition);
                ps2.executeUpdate();
            }

            con.commit();
            LOGGER.info("Registered Admin: " + adminId + " (" + currName + ")");
            return true;

        } catch (SQLIntegrityConstraintViolationException dup) {
            setError("Duplicate: user_id/username or admin profile already exists.");
            return false;
        } catch (SQLException e) {
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error registering admin " + adminId, e);
            return false;
        }
    }
}
