package edu.univ.erp.model;

/* This is a datatype that stores the details of a given course.
It is used by the StudentDropsCourse function in the backend, by StudentCourseMiddleware for middleware
It is also used when a student tries to access the course catalog for registration or
tries to see the list of the courses they have registered from
*/

public class CourseSectionInfo {

    public final int sectionId;
    public final String courseCode;
    public final String title;
    public final String credits;
    public final String semester;
    public final int year;
    public final String sectionLetter;
    public final int capacity;
    public final int currEnrollment;
    public final Integer instructorId;    // may be null
    public final String instructorName;   // may be null

    public CourseSectionInfo(int sectionId,
                             String courseCode,
                             String title,
                             String credits,
                             String semester,
                             int year,
                             String sectionLetter,
                             int capacity,
                             int currEnrollment,
                             Integer instructorId,
                             String instructorName) {

        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.semester = semester;
        this.year = year;
        this.sectionLetter = sectionLetter;
        this.capacity = capacity;
        this.currEnrollment = currEnrollment;
        this.instructorId = instructorId;
        this.instructorName = instructorName;
    }

    @Override
    public String toString() {
        return courseCode + " - " + title + " (" + semester + " " + year + ")";
    }
}

