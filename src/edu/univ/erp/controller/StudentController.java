package edu.univ.erp.controller;


import edu.univ.erp.service.student.*;
//import edu.univ.erp.service.student.CourseAdditionFunctions.*;
import edu.univ.erp.model.*;

import java.sql.SQLException;
import java.util.List;

public class StudentController {

    public static List<CourseSectionInfo> viewAvailableCourseSections(String semester, Integer year) {
        return CourseAdditionFunctions.viewAvailableCourseSections(semester, year);
    }

    public static boolean registerStudentInCourse(int studentId, String courseCode) {
        return CourseAdditionFunctions.registerStudentInCourse(studentId, courseCode);
    }

    public static String getCourseAdditionLastError() {
        return CourseAdditionFunctions.getLastError();
    }

    public static String getStudentChecksLastError() {
        return StudentChecksCourses.getLastError();
    }

    public static List<CourseSectionInfo> getEnrolledSectionsForStudent(int studentId) {
        return StudentChecksCourses.getEnrolledSections(studentId);
    }

    public static List<CourseSectionInfo> getEnrolledSectionsForStudentBySem(int studentId, int year, String semester) {
        return StudentChecksCourses.getEnrolledSectionsByYearAndSemester(studentId, year, semester);
    }

    public static boolean dropEnrollment(int studentId, int sectionId) {
        boolean ok = StudentDropsCourse.dropStudentFromSection(studentId, sectionId);
        return ok;
    }

    public static List<StudentComponentScore> getComponentScoresForStudentInSection(int studentId, int sectionId) {
        return StudentChecksScore.getScoresForStudentInSection(studentId, sectionId);
    }

    public static Long findEnrollmentId(int studentId, int sectionId) {
        return StudentChecksGrades.findEnrollmentId(studentId, sectionId);
    }

    public static StudentChecksGrades.FinalGradeRow getFinalGradeForEnrollment(long enrollmentId) {
        return StudentChecksGrades.getFinalGradeForEnrollment(enrollmentId);
    }

    public static Double computeSGPA(int studentId) {
        return StudentChecksGrades.computeSGPA(studentId);
    }

    public static String getLastBackendError() {
        return StudentChecksGrades.getLastError();
    }

    public static List<ClassTiming> getTimingsForStudentM(int studentId) throws SQLException {
        return TimetableService.getTimingsForStudent(studentId);
    }
}
