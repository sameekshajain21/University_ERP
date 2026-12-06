package edu.univ.erp.controller;

import edu.univ.erp.service.instructor.*;
import edu.univ.erp.model.*;

import java.sql.SQLException;
import java.util.*;
import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;


public class InstructorController {
    private static final Logger LOGGER = Logger.getLogger(InstructorController.class.getName());

    public static List<CourseSectionInfo> getSectionsForInstructor(int instructorId, String semester, int year) throws SQLException {
        return InstructorChecksSectionAndEnrollments.mySections(instructorId, semester, year);
    }

    public static List<Student> getStudentsInSection(int sectionId) throws SQLException {
        return InstructorChecksSectionAndEnrollments.studentsInSection(sectionId);
    }

    public static List<Component> getComponentsForSection(int sectionId) {
        return CourseComponentsFunctions.listComponents(sectionId);
    }

    public static boolean addComponent(int sectionId, String name, double weight) {
        return CourseComponentsFunctions.InstructorAddComponent(sectionId, name, weight);
    }

    public static String getLastError() {
        return CourseComponentsFunctions.getLastError();
    }

    public static boolean isInstructorForSection(int instructorId, int sectionId) {
        try {
            return InstructorChecksSectionAndEnrollments.isInstructorOfSection(instructorId, sectionId);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Middleware error checking instructor-section mapping", ex);
            return false;
        }
    }

    public static boolean upsertScore(long enrollmentId, long componentId, double score) {
        return CourseScoreFunctions.upsertScore(enrollmentId, componentId, score);
    }

    public static Map<Long, Double> getScoresForEnrollment(long enrollmentId) {
        return CourseScoreFunctions.getScoresForEnrollment(enrollmentId);
    }

    public static String getScoreLastError() {
        return CourseScoreFunctions.getLastError();
    }

    public static boolean computeFinalGrade(int sectionId) {
        return CourseGradeFunctions.computeFinalGrades(sectionId);
    }

    public static String getCourseGradeLastError() {
        return CourseGradeFunctions.getLastError();
    }

    public static boolean exportGradesCsvForSection(int sectionId, File out) {
        return CourseGradeFunctions.exportGradesCsvForSection(sectionId, out);
    }




}
