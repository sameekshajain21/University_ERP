package edu.univ.erp.service.admin;
import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.security.IdentifyUser;
import edu.univ.erp.model.AddOperationResult;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// Function for admin to be able to add a Student
public class AdminRegistersStudent {
    private static final Logger LOGGER = Logger.getLogger(AdminRegistersStudent.class.getName());
    private static String lastError = "";
    public static String getLastError() { return lastError; }
    private static void setError(String m) { lastError = m; LOGGER.warning("Error while registering Student: " + m); }


    public static boolean adminRegistersStudent(int studentId, String username, String plainPassword, String name,
                                                String degree, String program, int currentSemester, int yearOfGraduation){
        lastError = "";

        // Check if the inputs given by the admin for the student info are correct or not
        if(String.valueOf(studentId).length()==0){
            setError("Student id cannot be left empty.");
            return false;
        }
        if (studentId < 0) {
            setError("Student Id cannot be negative.");
            return false;
        }

        if (studentId < 2020001 || studentId > 2100999) {
            setError("Student Id must be of format (YYYY-XXX).");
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
            setError("Student name is a required field.");
            return false;
        }
        if (degree == null || degree.isBlank())
        { setError("Degree is a required field.");
            return false;
        }
        if (program == null || program.isBlank()){
            setError("Program is a required field.");
            return false;
        }

        // Check if semester and graduation year enter is within limits
        if (currentSemester < 1 || currentSemester > 10){
            setError("Current semester must be between 1 and 10.");
            return false; }
        if (yearOfGraduation < 2000 || yearOfGraduation > 2155){
            setError("Year of graduation out of range.");
            return false; }

        String currUname = username.trim();
        String currName = name.trim();
        String currDeg = degree.trim();
        String currProg  = program.trim();
        String currHash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));

        final String insertAuth =
                "INSERT INTO Auth_db.users_auth (user_id, username, role, password_hash, status) " +
                        "VALUES (?, ?, 'Student', ?, 'ACTIVE')";

        final String insertErp =
                "INSERT INTO Erp_db.students (student_id, name, degree, program, current_semester, year_of_graduation) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null){
                setError("DB connection failed.");
                return false;
            }

            con.setAutoCommit(false);

            // Adding student to the auth database
            try (PreparedStatement ps1 = con.prepareStatement(insertAuth)) {
                ps1.setInt(1, studentId);
                ps1.setString(2, currUname);
                ps1.setString(3, currHash);
                ps1.executeUpdate();
            }

            // Adding student to erp database
            try (PreparedStatement ps2 = con.prepareStatement(insertErp)) {
                ps2.setInt(1, studentId);
                ps2.setString(2, currName);
                ps2.setString(3, currDeg);
                ps2.setString(4, currProg);
                ps2.setInt(5, currentSemester);
                ps2.setInt(6, yearOfGraduation);
                ps2.executeUpdate();
            }

            con.commit();
            LOGGER.info("Registered Student: " + currUname + " (" + currName + ")");
            return true;

        } catch (SQLIntegrityConstraintViolationException same) {
            setError("Duplicate found: user_id/username or student profile already exists.");
            return false;
        } catch (SQLException e) {
            setError("DB error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "DB error registering student " + studentId, e);
            return false;
        }
    }
}
