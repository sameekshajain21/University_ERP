package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;
import edu.univ.erp.service.admin.AdminChangesSettings;
import edu.univ.erp.service.admin.AdminChangesSettings.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StudentDropsCourse {
    private static final Logger LOGGER = Logger.getLogger(StudentDropsCourse.class.getName());
    private static String lastError = "";
    public static String getLastError(){
        return lastError;
    }
    private static void setError(String m){
        lastError = m;
        LOGGER.warning("Error in dropping course: " + m);
    }

    /*
     Function to drop a course
     First it is checked if the drop deadline has passed or not
     Then the enrollment status of the student is changed and the section enrollment is decreased
     */

    public static boolean dropStudentFromSection(int studentId, int sectionId) {
        lastError = "";

        if (AdminChangesSettings.isMaintenanceModeOn()) {
            setError("System is in maintenance mode. Changes are disabled. Cannot drop course.");
            return false;
        }
        // Check drop deadline from settings
        try {
            LocalDateTime dropDeadline = AdminChangesSettings.getCourseDropDeadline();
            if (dropDeadline != null && LocalDateTime.now().isAfter(dropDeadline)) {
                setError("Drop deadline has passed. You cannot drop this course.");
                return false;
            }
        } catch (Exception ex) {
            setError("Failed to read drop deadline: " + ex.getMessage());
            return false;
        }

        String selectEnrollmentSql = "SELECT enrollment_id, status FROM Erp_db.enrollments WHERE student_id=? AND section_id=? LIMIT 1";
        String selectSectionForUpdate = "SELECT curr_enrollment_count FROM Erp_db.sections WHERE section_id=? FOR UPDATE";
        String updateEnrollment = "UPDATE Erp_db.enrollments SET status='DROPPED' WHERE enrollment_id=?";
        String updateSection = "UPDATE Erp_db.sections SET curr_enrollment_count = curr_enrollment_count - 1 WHERE section_id=? AND curr_enrollment_count > 0";

        try (Connection con = new DatabaseConnector().getConnection()) {
            if (con == null) {
                setError("db connection failed.");
                return false;
            }
            con.setAutoCommit(false);

            try {
                int enrollmentId;
                try (PreparedStatement ps = con.prepareStatement(selectEnrollmentSql)) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, sectionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            setError("You are not enrolled in the selected section.");
                            con.rollback();
                            return false;
                        }
                        enrollmentId = rs.getInt("enrollment_id");
                        String status = rs.getString("status");
                        if (!"ENROLLED".equalsIgnoreCase(status)) {
                            setError("Enrollment is not active (status=" + status + ").");
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement psSec = con.prepareStatement(selectSectionForUpdate)) {
                    psSec.setInt(1, sectionId);
                    try (ResultSet rs = psSec.executeQuery()) {
                        if (!rs.next()) {
                            setError("Section not found: " + sectionId);
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement psUpdateEnroll = con.prepareStatement(updateEnrollment)) {
                    psUpdateEnroll.setInt(1, enrollmentId);
                    int u = psUpdateEnroll.executeUpdate();
                    if (u != 1) {
                        setError("Failed to update enrollment status.");
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement psUpdateSec = con.prepareStatement(updateSection)) {
                    psUpdateSec.setInt(1, sectionId);
                    psUpdateSec.executeUpdate(); // if zero rows, it was already 0 — still okay
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                try {con.rollback();}
                catch (Exception ignore) {}
                setError("DB error while dropping: " + ex.getMessage());
                return false;
            } finally {
                try {con.setAutoCommit(true); } catch (Exception ignore) {}
            }
        } catch (SQLException ex) {
            setError("DB error: " + ex.getMessage());
            LOGGER.log(Level.SEVERE, "DB error dropping student " + studentId + " from section " + sectionId, ex);
            return false;
        }
    }
}
