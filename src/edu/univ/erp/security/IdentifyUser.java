package edu.univ.erp.security;

import edu.univ.erp.infrastructure.DatabaseConnector;
import java.sql.*;

/*
This does not do any verification, it just sends queries to the database and gets information abput a given user.
This is a backend function called by the middleware.
It returns information to the middleware and the middleware then gives it to the frontend
*/

public class IdentifyUser {

    // Gives the role of the given user or if the user is not found then returns null
    // So we should either get ADMIN, INSTRUCTOR, STUDENT or null
    public static String getRoleForUsername(String username) throws SQLException{

        DatabaseConnector connector = new DatabaseConnector();
        Connection conn = connector.getConnection();

        String sql = "SELECT role FROM Auth_DB.Users_auth WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("role");
                return null;
            }
        }

    }

    // Gets the hash password stored in the users_auth for comparison with the password that the user has entered.
    public static String getPasswordHashForUsername(String username) throws SQLException{

        DatabaseConnector connector = new DatabaseConnector();
        Connection conn = connector.getConnection();

        String sql = "SELECT password_hash FROM Auth_DB.Users_auth WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("password_hash");
                return null;
            }
        }
    }

    // Gets the user_id stored in the users_auth for the given username or it gives null if that user dooes not exist
    public static int getUserIdForUsername(String username) throws SQLException {

        DatabaseConnector connector = new DatabaseConnector();
        Connection conn = connector.getConnection();

        String sql = "SELECT user_id FROM Auth_DB.Users_auth WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("user_id");
                return -1;
            }
        }
    }

    // Updates the last login of that particular user
    public static void updateLastLogin(String username) throws SQLException {

        DatabaseConnector connector = new DatabaseConnector();
        Connection conn = connector.getConnection();

        String sql = "UPDATE Auth_DB.Users_auth SET last_login = NOW() WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    public static LoginVerification.UserAuthInfo getAuthInfo(String username) throws SQLException {
        String sql = "SELECT user_id, password_hash, status, failed_attempts FROM Auth_db.users_auth WHERE username = ? LIMIT 1";

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LoginVerification.UserAuthInfo info = new LoginVerification.UserAuthInfo();
                    info.userId = rs.getInt("user_id");
                    info.passwordHash = rs.getString("password_hash");
                    info.status = rs.getString("status");
                    info.failedAttempts = rs.getInt("failed_attempts");
                    return info;
                }
            }
        }
        return null;
    }

}


