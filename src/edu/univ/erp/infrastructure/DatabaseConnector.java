package edu.univ.erp.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central place for opening database connections.
 * Keeps the legacy connect_to_server signature for compatibility while exposing getConnection().
 */
public class DatabaseConnector {
    private static final Logger LOGGER = Logger.getLogger(DatabaseConnector.class.getName());
    private static final String URL = "jdbc:postgresql://localhost:6432/universityERP2";
    private static final String USER = "postgres";
    private static final String PASSWORD = "12345";

    /**
     * Creates and returns a new database connection.
     * Returns null if the connection fails.
     */
    public Connection getConnection() {
        try {
            LOGGER.info("Trying to connect to database...");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            LOGGER.info("Connected to database successfully!");
            return connection;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Connection failed!", e);
            return null;
        }
    }

    // Temporary bridge so existing code keeps working during the refactor.
    public Connection connect_to_server() {
        return getConnection();
    }
}
