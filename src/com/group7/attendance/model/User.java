package com.group7.attendance.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a user (student) in the Attendance Management System.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String fullName;
    private String matricNo;
    private String department;

    public User(String fullName, String matricNo, String department) {
        this.fullName = fullName;
        this.matricNo = matricNo;
        this.department = department;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMatricNo() {
        return matricNo;
    }

    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(matricNo, user.matricNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricNo);
    }
    
    public String toCSV() {
        return escapeCSV(fullName) + "," + escapeCSV(matricNo) + "," + escapeCSV(department);
    }
    
    public static User fromCSV(String csvLine) {
        String[] parts = csvLine.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        if (parts.length >= 3) {
            return new User(unescapeCSV(parts[0]), unescapeCSV(parts[1]), unescapeCSV(parts[2]));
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
