package edu.univ.erp.model;

// This database gives a student. It is used when a instructor wants to see a list of the students enrolled in their course.

public class Student {
    public final int studentId;
    public final String name;
    public final String program;
    public final int currentSemester;
    public final int enrollmentId;

    public Student(int studentId, String name, String program, int currentSemester, int enrollmentId) {
        this.studentId = studentId;
        this.name = name;
        this.program = program;
        this.currentSemester = currentSemester;
        this.enrollmentId = enrollmentId;
    }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}
