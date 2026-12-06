package edu.univ.erp.security;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.model.AddOperationResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class VerifyAdmin {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Logger LOGGER = Logger.getLogger(VerifyAdmin.class.getName());


    public static AddOperationResult verifyAdmin(String userName, String plainPassword) {

        final String getAuthQ = "SELECT password_hash, role, status, failed_attempts FROM Auth_db.users_auth WHERE username = ? LIMIT 1";

        final String incFailQ = "UPDATE Auth_db.users_auth SET failed_attempts = failed_attempts + 1 WHERE username = ?";
        final String lockAccountQ = "UPDATE Auth_db.users_auth SET status = 'LOCKED' WHERE username = ? LIMIT 1 = ?";
        final String resetFailsQ = "UPDATE Auth_db.users_auth SET failed_attempts = 0 WHERE username = ?";

        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null) return new AddOperationResult(false, "DB connection failed.");

            String hashed = null;
            String role = null;
            String status = null;
            int failedAttempts = 0;

            // read auth row
            try (PreparedStatement ps = con.prepareStatement(getAuthQ)) {
                ps.setString(1, userName);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        hashed = rs.getString("password_hash");
                        role = rs.getString("role");
                        status = rs.getString("status");
                        failedAttempts = rs.getInt("failed_attempts");
                    } else {
                        return new AddOperationResult(false, "Admin user not found.");
                    }
                }
            }

            // quick checks
            if (!"Admin".equalsIgnoreCase(role)) {
                return new AddOperationResult(false, "Only Admin accounts can perform this action.");
            }
            if (!"ACTIVE".equalsIgnoreCase(status)) {
                if ("LOCKED".equalsIgnoreCase(status)) {
                    return new AddOperationResult(false, "Account locked due to too many failed attempts.");
                } else {
                    return new AddOperationResult(false, "Admin account not active.");
                }
            }
            if (hashed == null || hashed.isEmpty()) {
                return new AddOperationResult(false, "No password set for admin.");
            }

            // Compare passwords (BCrypt check)
            boolean ok = PasswordHashing.checkPassword(plainPassword, hashed);

            if (!ok) {
                // increment failed attempts
                try (PreparedStatement ps = con.prepareStatement(incFailQ)) {
                    ps.setString(1, userName);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    // not fatal for caller, but return an error
                    return new AddOperationResult(false, "DB error updating attempt counter: " + e.getMessage());
                }

                int attemptsLeft = MAX_FAILED_ATTEMPTS - (failedAttempts + 1);
                if (attemptsLeft <= 0) {
                    // lock the account
                    try (PreparedStatement ps = con.prepareStatement(lockAccountQ)) {
                        ps.setString(1, userName);
                        ps.executeUpdate();
                    } catch (SQLException e) {
                        return new AddOperationResult(false, "DB error locking account: " + e.getMessage());
                    }
                    return new AddOperationResult(false, "Password incorrect. Account locked after " + MAX_FAILED_ATTEMPTS + " failed attempts.");
                } else {
                    return new AddOperationResult(false, "Password incorrect. Attempts left: " + attemptsLeft);
                }
            }

            // success: reset failed attempts to 0 (clear counter)
            try (PreparedStatement ps = con.prepareStatement(resetFailsQ)) {
                ps.setString(1, userName);
                ps.executeUpdate();
            } catch (SQLException e) {
                // If resetting fails, we still treat verification as success but warn
                return new AddOperationResult(true, "Verified, but failed to reset attempt counter: " + e.getMessage());
            }

            return new AddOperationResult(true, "Verified");

        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Database error verifying admin for user " + userName, ex);
            return new AddOperationResult(false, "DB error: " + ex.getMessage());
        }
    }
    public static AddOperationResult verifyAdminWithId(int adminUserId, String plainPassword) {
        String lastError = "";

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

            boolean ok = PasswordHashing.checkPassword(plainPassword, hashed);
            if (!ok) {
                return new AddOperationResult(false, "Password incorrect.");
            }

            // if the password is correct them settings for maintainence can be changed

        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Database error verifying admin by id " + adminUserId, ex);
            return new AddOperationResult(false, "DB error: " + ex.getMessage());
        }
        return new AddOperationResult(true, "");
    }

}

