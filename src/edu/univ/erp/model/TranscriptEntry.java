package edu.univ.erp.model; // choose your package

public class TranscriptEntry {
    public final long enrollmentId;
    public final String courseCode;
    public final String courseTitle;   // optional, may be null depending on your schema
    public final double finalMarks;
    public final String finalGrade;
    public final int credits;

    public TranscriptEntry(long enrollmentId, String courseCode, String courseTitle,
                           double finalMarks, String finalGrade, int credits) {
        this.enrollmentId = enrollmentId;
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.finalMarks = finalMarks;
        this.finalGrade = finalGrade;
        this.credits = credits;
    }
}

