package edu.univ.erp.service.instructor;

import edu.univ.erp.infrastructure.DatabaseConnector;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import edu.univ.erp.service.admin.AdminChangesSettings;
import  edu.univ.erp.model.Component;

// Hold the functionality related to addition or components to a course by an instructor.
public class CourseComponentsFunctions{
    private static final Logger LOGGER = Logger.getLogger(CourseComponentsFunctions.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }

    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in Component Function: " + m);
    }

    public static boolean InstructorAddComponent(int sectionId, String name, double componentWt){
        lastError = "";

        if (AdminChangesSettings.isMaintenanceModeOn()) {
            setError("System is in maintenance mode. Changes are disabled. Cannot add component.");
            return false; // or null / appropriate failure
        }
        if(name == null || name.isBlank()){
            setError("Component name required.");
            return false;
        }

        if (componentWt < 0 || componentWt > 100){
            setError("Weight must be between 0 and 100.");
            return false;
        }

        String queryForSum = "SELECT COALESCE(SUM(component_weight),0) FROM Erp_db.assessment_components WHERE section_id=?";
        String queryForInsertion = "INSERT INTO Erp_db.assessment_components(section_id, name, component_weight) VALUES (?,?,?)";

        try(Connection con = new DatabaseConnector().getConnection()){
            double currTotalComponentWt = 0;
            try (PreparedStatement ps = con.prepareStatement(queryForSum)) {
                ps.setInt(1, sectionId);
                try (ResultSet rs = ps.executeQuery()){
                    if (rs.next())
                        currTotalComponentWt = rs.getDouble(1); }
            }
            if (Math.round((currTotalComponentWt + componentWt)*100.0)/100.0 > 100.0){
                setError("Adding this component would exceed 100% total weight.");
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(queryForInsertion)){
                ps.setInt(1, sectionId);
                ps.setString(2, name.trim());
                ps.setDouble(3, componentWt);
                ps.executeUpdate();
                return true;
            }
        }catch(SQLException e){
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error while adding/listing component for section " + sectionId, e);
            return false;
        }
    }

    // returns the list of all the already set components for a course
    public static List<Component> listComponents(int sectionId) {
        String sql = "SELECT component_id, name, component_weight FROM Erp_db.assessment_components WHERE section_id=? ORDER BY component_id";

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();

            List<Component> out = new ArrayList<>();

            while (rs.next()) {
                long id = rs.getLong("component_id");
                String name = rs.getString("name");
                double wt = rs.getDouble("component_weight");

                out.add(new Component(id, name, wt));
            }
            return out;

        } catch (SQLException e) {
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error listing components for section " + sectionId, e);
            return Collections.emptyList();
        }
    }
}
