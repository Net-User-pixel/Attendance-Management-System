package com.group7.attendance.model;

import java.io.Serializable;

/**
 * Represents a single attendance entry for a user at a specific meeting.
 */
public class AttendanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String matricNo;
    private String meetingId;
    private String attendanceDate;
    private String attendanceTime;

    public AttendanceRecord(String matricNo, String meetingId, String attendanceDate, String attendanceTime) {
        this.matricNo = matricNo;
        this.meetingId = meetingId;
        this.attendanceDate = attendanceDate;
        this.attendanceTime = attendanceTime;
    }

    public String getMatricNo() {
        return matricNo;
    }

    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }

    public String getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(String attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public String getAttendanceTime() {
        return attendanceTime;
    }

    public void setAttendanceTime(String attendanceTime) {
        this.attendanceTime = attendanceTime;
    }
    
    public String toCSV() {
        return escapeCSV(matricNo) + "," + 
               escapeCSV(meetingId) + "," + 
               escapeCSV(attendanceDate) + "," + 
               escapeCSV(attendanceTime);
    }
    
    public static AttendanceRecord fromCSV(String csvLine) {
        String[] parts = csvLine.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        if (parts.length >= 4) {
            return new AttendanceRecord(
                unescapeCSV(parts[0]), 
                unescapeCSV(parts[1]), 
                unescapeCSV(parts[2]), 
                unescapeCSV(parts[3])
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
