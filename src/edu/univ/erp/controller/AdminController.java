package edu.univ.erp.controller;

import edu.univ.erp.service.admin.*;
import edu.univ.erp.service.admin.AdminChangesSettings;
import edu.univ.erp.model.AddOperationResult;
import edu.univ.erp.service.admin.AdminAddsSectionTimings;
import java.util.List;

import java.time.LocalDateTime;
import java.util.Optional;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import static edu.univ.erp.security.VerifyAdmin.verifyAdminWithId;


public class AdminController {
    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    public static AddOperationResult registerStudent(int studentId, String username,
                                                     String password, String name, String degree, String program,
                                                     int currentSemester, int yearOfGraduation) throws SQLException {

        if (studentId < 0) {
            return new AddOperationResult(false, "Student Id cannot be negative.");
        }
        if (studentId < 2020001 || studentId > 2100999) {
            return new AddOperationResult(false, "Student Id must be of format (YYYY-XXX).");
        }
        if (username == null || username.isBlank()) {
            return new AddOperationResult(false, "Username is required.");
        }
        if (password == null || password.isBlank()) {
            return new AddOperationResult(false, "Password is required.");
        }
        if (name == null || name.isBlank()) {
            return new AddOperationResult(false, "Student name is required.");
        }

        try {
            boolean ok = AdminRegistersStudent.adminRegistersStudent(studentId, username, password, name,
                                                                    degree, program, currentSemester, yearOfGraduation);
            if (ok){
                return new AddOperationResult(true, "Student registered successfully.", studentId);
            } else {
                return new AddOperationResult(false, AdminRegistersStudent.getLastError());
            }

        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Unexpected error registering student " + studentId, ex);
            return new AddOperationResult(false, "Unexpected error: " + ex.getMessage());
        }
    }

    public static AddOperationResult registerInstructor(int newInstructorId, String username, String unhashedPassword,
                                                        String fullName, String department, String position) {

        if (newInstructorId < 0) {
            return new AddOperationResult(false, "Instructor ID cannot be negative.");
        }
        if (newInstructorId <= 100 || newInstructorId > 999) {
            return new AddOperationResult(false, "Instructor ID must be a 3 digit number.");
        }
        if (username == null || username.trim().isEmpty()) {
            return new AddOperationResult(false, "Username is required.");
        }
        if (unhashedPassword == null || unhashedPassword.trim().isEmpty()) {
            return new AddOperationResult(false, "Password is required.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return new AddOperationResult(false, "Instructor full name is required.");
        }
        if (department == null || department.trim().isEmpty()) {
            return new AddOperationResult(false, "Department is required.");
        }
        if (position == null || position.trim().isEmpty()) {
            return new AddOperationResult(false, "Position is required.");
        }


        try {
            boolean ok = AdminRegistersInstructor.adminRegistersInstructor(newInstructorId, username.trim(), unhashedPassword, fullName.trim(), department.trim(), position.trim());
            if(ok){
                // Addition of instructor was successful. Instructor Id will be returned.
                return new AddOperationResult(true, "Instructor registered successfully.", newInstructorId);
            }
            else{
                // Addition was unsessful. Middleware will send error message to frontend.
                String error = AdminRegistersInstructor.getLastError();
                String msg;
                if (error == null || error.isBlank()) {
                    msg = "Failed to register instructor due to technical issues.";
                }
                else{
                    msg = error;
                }
                return new AddOperationResult(false, msg);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Unexpected error while registering instructor " + newInstructorId, ex);
            return new AddOperationResult(false, "Unexpected error while registering instructor: " + ex.getMessage());
        }
    }

    public static AddOperationResult registerAdmin(int adminId, String username, String unhashedPassword,
                                                   String fullName, String office, String position){

        // check that all fields have been filled
        if (adminId < 0) {
            return new AddOperationResult(false, "Instructor ID cannot be negative.");
        }

        if (adminId <= 10000 || adminId > 99999) {
            return new AddOperationResult(false, "Admin ID must be a 5 digit number of format (YY-XXX).");
        }
        if (username == null || username.trim().isEmpty()){
            return new AddOperationResult(false, "Username is required.");
        }
        if (unhashedPassword == null || unhashedPassword.trim().isEmpty()){
            return new AddOperationResult(false, "Password is required.");
        }
        if (fullName == null || fullName.trim().isEmpty()){
            return new AddOperationResult(false, "Admin full name is required.");
        }
        if (office == null || office.trim().isEmpty()){
            return new AddOperationResult(false, "Office is required.");
        }
        if (position == null || position.trim().isEmpty()){
            return new AddOperationResult(false, "Position is required.");
        }

        try{
            boolean ok = AdminRegistersAdmin.adminRegistersAdmin(adminId, username.trim(), unhashedPassword,
                    fullName.trim(), office.trim(), position.trim());
            if(ok == true){
                return new AddOperationResult(true, "Admin created successfully.", adminId);
            }
            else{
                String error = AdminRegistersAdmin.getLastError();
                String msg;
                if (error == null || error.isBlank()) {
                    msg = "Failed to register admin (backend).";
                } else {
                    msg = error;
                }
                return new AddOperationResult(false, msg);
            }
        }catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Unexpected error while registering admin " + adminId, ex);
            return new AddOperationResult(false, "Unexpected error while registering admin: " + ex.getMessage());
        }

    }

    public static AddOperationResult addCourse(String courseCode, String title, String credits, String semester, String department){

        // Checks to make sure than input is correct
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return new AddOperationResult(false, "Course code is required.");
        }
        if (courseCode.trim().length() > 16) {
            return new AddOperationResult(false, "Course code must be 16 characters or less.");
        }
        if (title == null || title.trim().isEmpty()) {
            return new AddOperationResult(false, "Course title is required.");
        }
        if (title.trim().length() > 80) {
            return new AddOperationResult(false, "Course title must be 80 characters or less.");
        }
        if (credits == null || !(credits.equals("1") || credits.equals("2") || credits.equals("4"))) {
            return new AddOperationResult(false, "Credits must be one of: 1, 2, 4.");
        }
        if (semester == null || semester.trim().isEmpty()) {
            return new AddOperationResult(false, "Semester is required.");
        }
        if (!(semester.equals("Summer") || semester.equals("Monsoon") || semester.equals("Winter"))) {
            return new AddOperationResult(false, "Semester must be one of: Summer, Monsoon, Winter.");
        }
        if (department == null || department.trim().isEmpty()) {
            return new AddOperationResult(false, "Department is required.");
        }

        try {
            boolean ok = AdminAddsCourse.adminAddsCourse(courseCode.trim(), title.trim(), credits, semester.trim(), department.trim());

            if (ok) {
                return new AddOperationResult(true, "Course added successfully.");
            } else {
                String err = AdminAddsCourse.getLastError();
                String msg;
                if (err == null || err.isBlank()) {
                    msg = "Failed to add course (backend).";
                } else {
                    msg = err;
                }
                return new AddOperationResult(false, msg);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Unexpected error while adding course " + courseCode, ex);
            return new AddOperationResult(false, "Unexpected error while adding course: " + ex.getMessage());
        }
    }

    public static AddOperationResult assignSectionAndInstructor(String courseCode, String sectionLetter, String semester, int year,
                                                                int capacity, String room, int instructorId) {

        // Checks to make sure that each entry has been added
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return new AddOperationResult(false, "Course code is required.");
        }
        if (sectionLetter == null || sectionLetter.trim().isEmpty()) {
            return new AddOperationResult(false, "Section letter is required.");
        }
        if (sectionLetter.length() > 1) {
            return new AddOperationResult(false, "Section letter should be a single letter.");
        }
        if (semester == null || semester.trim().isEmpty()) {
            return new AddOperationResult(false, "Semester is required.");
        }
        if (!(semester.equals("Summer") || semester.equals("Monsoon") || semester.equals("Winter"))) {
            return new AddOperationResult(false, "Semester must be Summer, Monsoon, or Winter.");
        }
        if (year < 2020 || year > 2100) {
            return new AddOperationResult(false, "Year must be between 2020 and 2100.");
        }
        if (capacity <= 0) {
            return new AddOperationResult(false, "Capacity must be > 0.");
        }
        if (room == null || room.trim().isEmpty()) {
            return new AddOperationResult(false, "Room is required.");
        }

        try {
            Integer sectionId = AdminAssignsInstructorAndSection.AdminAssignsSecAndInstructor(courseCode, sectionLetter, semester,
                                                                                        year, capacity, room, instructorId);
            if (sectionId != null) {
                return new AddOperationResult(true, "Section created and instructor assigned successfully.", sectionId);
            }
            else{
                String err = AdminAssignsInstructorAndSection.getLastError();
                if (err == null || err.isBlank())
                    err = "Failed to assign section/instructor.";
                return new AddOperationResult(false, err);
            }

        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Unexpected error while assigning section/instructor for course " + courseCode, ex);
            return new AddOperationResult(false, "Unexpected error: " + ex.getMessage());
        }
    }

    public static boolean setCurrentSemester(String semester) {
        return AdminChangesSettings.setCurrentSemester(semester);
    }

    public static String getCurrentSemester() {
        return AdminChangesSettings.getCurrentSemester();
    }

    public static boolean setCourseAddDeadline(LocalDateTime dt) {
        return AdminChangesSettings.setCourseAddDeadline(dt);
    }

    public static Optional<LocalDateTime> getCourseAddDeadline() {
        return Optional.ofNullable(AdminChangesSettings.getCourseAddDeadline());
    }

    public static boolean setCourseDropDeadline(LocalDateTime dt) {
        return AdminChangesSettings.setCourseDropDeadline(dt);
    }

    public static Optional<LocalDateTime> getCourseDropDeadline() {
        return Optional.ofNullable(AdminChangesSettings.getCourseDropDeadline());
    }

    public static String getSetting(String key) {
        return AdminChangesSettings.getSettingFromDatabase(key);
    }

    public static AddOperationResult setMaintenanceMode(int adminUserId, boolean on, String passwordPlain) {
        return AdminChangesSettings.verifyAdminAndSetMaintenance(adminUserId, on, passwordPlain);
    }

    public static AddOperationResult addTiming(String courseCode, String day, String startTime, String endTime, String room, String classType) {
        boolean ok = AdminAddsSectionTimings.addTimingByCourseCode(courseCode, day, startTime, endTime, room, classType);
        if (ok)
            return new AddOperationResult(true, "Timing added");
        return new AddOperationResult(false, AdminAddsSectionTimings.getLastError());
    }

    public static List<AdminAddsSectionTimings.TimingRow> listTimings(String courseCode) {
        return AdminAddsSectionTimings.listTimingsByCourseCode(courseCode);
    }

    public static AddOperationResult verifyAdminM(int adminUserId, String plainPassword){
        return verifyAdminWithId(adminUserId, plainPassword);
    }

    public static String getLastError() {
        return AdminChangesSettings.getLastError();
    }

}
