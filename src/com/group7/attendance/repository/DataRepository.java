package com.group7.attendance.repository;

import com.group7.attendance.model.AttendanceRecord;
import com.group7.attendance.model.Meeting;
import com.group7.attendance.model.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class DataRepository {

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.csv";
    private static final String MEETINGS_FILE = DATA_DIR + "/meetings.csv";
    private static final String ATTENDANCE_FILE = DATA_DIR + "/attendance.csv";

    private List<User> users;
    private List<Meeting> meetings;
    private List<AttendanceRecord> attendanceRecords;

    public DataRepository() {
        users = new ArrayList<>();
        meetings = new ArrayList<>();
        attendanceRecords = new ArrayList<>();
        ensureDataDirectoryExists();
        loadAllData();
    }

    private void ensureDataDirectoryExists() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadAllData() {
        users.clear();
        meetings.clear();
        attendanceRecords.clear();

        loadUsers();
        loadMeetings();
        loadAttendanceRecords();
    }

    // --- USERS ---

    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                User user = User.fromCSV(line);
                if (user != null) {
                    users.add(user);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveUsers() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                bw.write(user.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean registerUser(User newUser) {
        for (User u : users) {
            if (u.getMatricNo().equalsIgnoreCase(newUser.getMatricNo())) {
                return false; // Duplicate matric number
            }
        }
        users.add(newUser);
        saveUsers();
        return true;
    }

    public User getUserByMatricNo(String matricNo) {
        for (User u : users) {
            if (u.getMatricNo().equalsIgnoreCase(matricNo)) {
                return u;
            }
        }
        return null;
    }
    
    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    // --- MEETINGS ---

    private void loadMeetings() {
        File file = new File(MEETINGS_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Meeting meeting = Meeting.fromCSV(line);
                if (meeting != null) {
                    meetings.add(meeting);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveMeetings() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(MEETINGS_FILE))) {
            for (Meeting meeting : meetings) {
                bw.write(meeting.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean addMeeting(Meeting newMeeting) {
        for (Meeting m : meetings) {
            if (m.getMeetingId().equalsIgnoreCase(newMeeting.getMeetingId())) {
                return false; // Duplicate meeting ID
            }
        }
        meetings.add(newMeeting);
        saveMeetings();
        return true;
    }

    public List<Meeting> getAllMeetings() {
        return new ArrayList<>(meetings);
    }

    public Meeting getMeetingById(String meetingId) {
        for (Meeting m : meetings) {
            if (m.getMeetingId().equalsIgnoreCase(meetingId)) {
                return m;
            }
        }
        return null;
    }

    // --- ATTENDANCE RECORDS ---

    private void loadAttendanceRecords() {
        File file = new File(ATTENDANCE_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                AttendanceRecord record = AttendanceRecord.fromCSV(line);
                if (record != null) {
                    attendanceRecords.add(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveAttendanceRecords() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ATTENDANCE_FILE))) {
            for (AttendanceRecord record : attendanceRecords) {
                bw.write(record.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean markAttendance(AttendanceRecord record) {
        // Check if already attended
        for (AttendanceRecord r : attendanceRecords) {
            if (r.getMatricNo().equalsIgnoreCase(record.getMatricNo()) &&
                r.getMeetingId().equalsIgnoreCase(record.getMeetingId())) {
                return false; // Already marked for this meeting
            }
        }
        attendanceRecords.add(record);
        saveAttendanceRecords();
        return true;
    }

    public List<AttendanceRecord> getAllAttendanceRecords() {
        return new ArrayList<>(attendanceRecords);
    }

    public List<AttendanceRecord> getAttendanceByMatricNo(String matricNo) {
        List<AttendanceRecord> results = new ArrayList<>();
        for (AttendanceRecord r : attendanceRecords) {
            if (r.getMatricNo().equalsIgnoreCase(matricNo)) {
                results.add(r);
            }
        }
        return results;
    }
    
    public List<AttendanceRecord> getAttendanceByMeeting(String meetingId) {
        List<AttendanceRecord> results = new ArrayList<>();
        for (AttendanceRecord r : attendanceRecords) {
            if (r.getMeetingId().equalsIgnoreCase(meetingId)) {
                results.add(r);
            }
        }
        return results;
    }
    
    public void exportAttendanceToCSV(String filePath) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            // Write Header
            bw.write("Matriculation Number,Student Name,Department,Meeting ID,Meeting Title,Attendance Date,Attendance Time");
            bw.newLine();
            
            for (AttendanceRecord record : attendanceRecords) {
                User u = getUserByMatricNo(record.getMatricNo());
                Meeting m = getMeetingById(record.getMeetingId());
                
                String studentName = u != null ? u.getFullName() : "Unknown";
                String department = u != null ? u.getDepartment() : "Unknown";
                String meetingTitle = m != null ? m.getTitle() : "Unknown";
                
                String line = String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                        record.getMatricNo(),
                        studentName,
                        department,
                        record.getMeetingId(),
                        meetingTitle,
                        record.getAttendanceDate(),
                        record.getAttendanceTime()
                );
                bw.write(line);
                bw.newLine();
            }
        }
    }
}
