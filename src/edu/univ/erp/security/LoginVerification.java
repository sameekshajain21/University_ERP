package edu.univ.erp.security;

import java.sql.*;
import edu.univ.erp.security.PasswordHashing;
import edu.univ.erp.security.IdentifyUser;
import edu.univ.erp.infrastructure.DatabaseConnector;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginVerification {

        private static final int MAX_ATTEMPTS = 5;
        private static final Logger LOGGER = Logger.getLogger(LoginVerification.class.getName());

        public static boolean verifyCredentials(String username, String password) {
            try {
                // Fetch user info, including current failed_attempts and status
                UserAuthInfo info = IdentifyUser.getAuthInfo(username);
                if (info == null) {
                    return false;
                }

                // Check if account is already locked
                if ("LOCKED".equalsIgnoreCase(info.status)) {
                    LOGGER.warning("Account already locked for user " + username);
                }

                // Compare password hash
                boolean matched = PasswordHashing.checkPassword(password, info.passwordHash);

                if (!matched) {
                    incrementFailedAttempts(info.userId, info.failedAttempts);

                    if (info.failedAttempts + 1 >= MAX_ATTEMPTS) {
                        lockAccount(info.userId);
                        LOGGER.warning("Account locked after too many failed attempts for user " + username);
                    }
                    return false;
                }

                // If matched, reset attempts to zero & update last login
                resetFailedAttempts(info.userId);
                IdentifyUser.updateLastLogin(username);
                return true;

            } catch (SQLException sq) {
                LOGGER.log(Level.SEVERE, "DB error during login for user " + username, sq);
                return false;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Unexpected error during login for user " + username, e);
                return false;
            }
        }

        private static void incrementFailedAttempts(int userId, int current) throws SQLException {
            String sql = "UPDATE Auth_db.users_auth SET failed_attempts = ? WHERE user_id = ?";
            try (Connection con = new DatabaseConnector().getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, current + 1);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
        }

        private static void resetFailedAttempts(int userId) throws SQLException {
            String sql = "UPDATE Auth_db.users_auth SET failed_attempts = 0 WHERE user_id = ?";
            try (Connection con = new DatabaseConnector().getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
        }

        private static void lockAccount(int userId) throws SQLException {
            String sql = "UPDATE Auth_db.users_auth SET status = 'LOCKED' WHERE user_id = ?";
            try (Connection con = new DatabaseConnector().getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
        }

        public static class UserAuthInfo {
            public int userId;
            public String passwordHash;
            public String status;
            public int failedAttempts;
        }
    }

