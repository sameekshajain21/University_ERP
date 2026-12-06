package edu.univ.erp.service.instructor;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.service.admin.AdminChangesSettings;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// This class has the functionality for the score related functions for the instructor
public class CourseScoreFunctions{
    private static final Logger LOGGER = Logger.getLogger(CourseScoreFunctions.class.getName());
    private static String lastError = "";
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in a Score Function: " + m);
    }
    public static String getLastError(){
        return lastError;
    }

    public static boolean upsertScore(long enrollmentId, long componentId, double score){
        lastError = "";

        // The instructor cannot compute or add scores if system is in maintenance mode
        if (AdminChangesSettings.isMaintenanceModeOn()) {
            setError("System is in maintenance mode. Changes are disabled. Cannot give scores.");
            return false;
        }

        if (score < 0){
            setError("Score cannot be negative.");
            return false;
        }

        final String queryForComponentWt = """ 
                                            SELECT component_weight 
                                            FROM Erp_db.assessment_components 
                                            WHERE component_id = ?
                                            """;
        final String queryForUpsert = """
                INSERT INTO Erp_db.assessment_scores (enrollment_id, component_id, score)
                VALUES (?, ?, ?)
                ON CONFLICT (enrollment_id, component_id) DO UPDATE SET score = EXCLUDED.score
                """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement pst = con.prepareStatement(queryForComponentWt)) {

            pst.setLong(1, componentId);
            try (ResultSet rs = pst.executeQuery()){
                if (!rs.next()){
                    setError("Component not found: " + componentId);
                    return false;
                }
                double compMaxValue = rs.getDouble("component_weight");
                if (score > compMaxValue) {
                    setError("Score cannot exceed the component weight: " + compMaxValue + ".");
                    return false;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(queryForUpsert)){
                ps.setLong(1, enrollmentId);
                ps.setLong(2, componentId);
                ps.setDouble(3, score);
                ps.executeUpdate();
                return true;
            }

        }catch (SQLException e){
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error upserting score for enrollment " + enrollmentId + ", component " + componentId, e);
            return false;
        }
    }

    // function that returns the component id and scores for a given student using their enrollment id
    public static Map<Long, Double> getScoresForEnrollment(long enrollmentId) {
        lastError = "";

        String sql = "SELECT component_id, score FROM Erp_db.assessment_scores WHERE enrollment_id = ?";
        Map<Long, Double> out = new HashMap<>();
        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){
            ps.setLong(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    out.put(rs.getLong("component_id"), rs.getDouble("score"));
                }
            }
            return out;

        } catch (SQLException ex) {
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error fetching scores for enrollment " + enrollmentId, ex);
            return Collections.emptyMap();
        }
    }
}
