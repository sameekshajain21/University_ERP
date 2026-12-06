package edu.univ.erp.model;

import java.time.LocalTime;

public class ClassTiming {
    public final int sectionId;
    public final String day;         // "Monday", "Tuesday", ...
    public final LocalTime start;
    public final LocalTime end;
    public final String courseCode;
    public final String room;
    public final String classType;

    public ClassTiming(int sectionId, String day, LocalTime start, LocalTime end,
                      String courseCode, String room, String classType) {
        this.sectionId = sectionId;
        this.day = day;
        this.start = start;
        this.end = end;
        this.courseCode = courseCode;
        this.room = room;
        this.classType = classType;
    }

    @Override
    public String toString() {
        return "SectionTiming{" +
                "sectionId=" + sectionId +
                ", day='" + day + '\'' +
                ", start=" + start +
                ", end=" + end +
                ", courseCode='" + courseCode + '\'' +
                ", room='" + room + '\'' +
                ", classType='" + classType + '\'' +
                '}';
    }
}
