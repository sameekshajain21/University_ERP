package edu.univ.erp.model;

// This is a custom datatype representing a component and student's score for that component

public class StudentComponentScore {
    public final long enrollmentId;   // enrollment row id
    public final long componentId;
    public final String componentName;
    public final double componentWeight;
    public final Double score;        // nullable (null = no score yet)

    public StudentComponentScore(long enrollmentId, long componentId, String componentName, double componentWeight, Double score) {
        this.enrollmentId = enrollmentId;
        this.componentId = componentId;
        this.componentName = componentName;
        this.componentWeight = componentWeight;
        this.score = score;
    }
}

