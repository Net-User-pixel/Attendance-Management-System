package com.group7.attendance.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a scheduled meeting in the system.
 */
public class Meeting implements Serializable {
    private static final long serialVersionUID = 1L;

    private String meetingId;
    private String title;
    private String date;
    private String time;
    private String description;

    public Meeting(String meetingId, String title, String date, String time, String description) {
        this.meetingId = meetingId;
        this.title = title;
        this.date = date;
        this.time = time;
        this.description = description;
    }

    public String getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Meeting meeting = (Meeting) o;
        return Objects.equals(meetingId, meeting.meetingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(meetingId);
    }
    
    public String toCSV() {
        return escapeCSV(meetingId) + "," + 
               escapeCSV(title) + "," + 
               escapeCSV(date) + "," + 
               escapeCSV(time) + "," + 
               escapeCSV(description);
    }
    
    public static Meeting fromCSV(String csvLine) {
        String[] parts = csvLine.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        if (parts.length >= 5) {
            return new Meeting(
                unescapeCSV(parts[0]), 
                unescapeCSV(parts[1]), 
                unescapeCSV(parts[2]), 
                unescapeCSV(parts[3]), 
                unescapeCSV(parts[4])
            );
        }
        return null;
    }
    
    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    private static String unescapeCSV(String value) {
        if (value == null) return "";
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
            return value.replace("\"\"", "\"");
        }
        return value;
    }
}
