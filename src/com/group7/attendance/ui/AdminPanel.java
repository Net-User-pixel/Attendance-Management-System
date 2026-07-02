package com.group7.attendance.ui;

import com.group7.attendance.model.AttendanceRecord;
import com.group7.attendance.model.Meeting;
import com.group7.attendance.model.User;
import com.group7.attendance.repository.DataRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class AdminPanel extends JPanel {

    private MainFrame mainFrame;
    private DataRepository repository;
    
    private JTabbedPane tabbedPane;
    
    // Analytics Labels
    private JLabel lblTotalUsers;
    private JLabel lblTotalMeetings;
    private JLabel lblTotalAttendance;

    // Tables
    private JTable meetingsTable;
    private DefaultTableModel meetingsTableModel;
    
    private JTable attendanceTable;
    private DefaultTableModel attendanceTableModel;
    private TableRowSorter<DefaultTableModel> attendanceSorter;

    public AdminPanel(MainFrame mainFrame, DataRepository repository) {
        this.mainFrame = mainFrame;
        this.repository = repository;

        setOpaque(false);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_BOLD);
        tabbedPane.setBackground(Theme.BG_DARK);
        tabbedPane.setForeground(Theme.TEXT_SECONDARY);
        
        tabbedPane.addTab("Dashboard & Analytics", createAnalyticsPanel());
        tabbedPane.addTab("Manage Meetings", createManageMeetingsPanel());
        tabbedPane.addTab("Attendance Logs", createAttendanceLogsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel headerPanel = Theme.createCardPanel();
        headerPanel.setLayout(new BorderLayout());

        JLabel lblTitle = Theme.createLabel("Administrator Console", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY);
        
        JButton btnLogout = Theme.createPrimaryButton("Logout");
        btnLogout.setPreferredSize(new Dimension(100, 40));
        btnLogout.addActionListener(e -> mainFrame.logout());

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panel.setOpaque(false);
        
        lblTotalUsers = Theme.createLabel("Total Users: 0", Theme.FONT_HEADER, Theme.TEXT_PRIMARY);
        lblTotalMeetings = Theme.createLabel("Total Meetings: 0", Theme.FONT_HEADER, Theme.TEXT_PRIMARY);
        lblTotalAttendance = Theme.createLabel("Total Attendance Records: 0", Theme.FONT_HEADER, Theme.TEXT_PRIMARY);
        
        JPanel c1 = Theme.createCardPanel();
        c1.add(lblTotalUsers);
        
        JPanel c2 = Theme.createCardPanel();
        c2.add(lblTotalMeetings);
        
        JPanel c3 = Theme.createCardPanel();
        c3.add(lblTotalAttendance);
        
        panel.add(c1);
        panel.add(c2);
        panel.add(c3);
        
        return panel;
    }

    private JPanel createManageMeetingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Create Meeting Form
        JPanel formPanel = Theme.createCardPanel();
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(Theme.createLabel("Meeting ID", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        JTextField idField = Theme.createTextField("");
        gbc.gridx = 1;
        formPanel.add(idField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(Theme.createLabel("Title", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        JTextField titleField = Theme.createTextField("");
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(Theme.createLabel("Date (YYYY-MM-DD)", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        JTextField dateField = Theme.createTextField("");
        gbc.gridx = 1;
        formPanel.add(dateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(Theme.createLabel("Time (HH:MM)", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        JTextField timeField = Theme.createTextField("");
        gbc.gridx = 1;
        formPanel.add(timeField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(Theme.createLabel("Description", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        JTextField descField = Theme.createTextField("");
        gbc.gridx = 1;
        formPanel.add(descField, gbc);
        
        gbc.gridx = 1; gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        JButton btnCreate = Theme.createPrimaryButton("Create Meeting");
        formPanel.add(btnCreate, gbc);
        
        btnCreate.addActionListener(e -> {
            String id = idField.getText().trim();
            String title = titleField.getText().trim();
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            String desc = descField.getText().trim();
            
            if(id.isEmpty() || title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill required fields (ID, Title, Date, Time).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Meeting newMeeting = new Meeting(id, title, date, time, desc);
            if(repository.addMeeting(newMeeting)) {
                JOptionPane.showMessageDialog(this, "Meeting created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                idField.setText("");
                titleField.setText("");
                dateField.setText("");
                timeField.setText("");
                descField.setText("");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Meeting ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Meetings Table
        String[] cols = {"Meeting ID", "Title", "Date", "Time", "Description"};
        meetingsTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        meetingsTable = new JTable(meetingsTableModel);
        JScrollPane scrollPane = new JScrollPane(meetingsTable);
        Theme.styleTable(meetingsTable, scrollPane);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAttendanceLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top actions
        JPanel topPanel = Theme.createCardPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 5));
        
        topPanel.add(Theme.createLabel("Search by Matric No: ", Theme.FONT_BOLD, Theme.TEXT_SECONDARY));
        JTextField searchField = Theme.createTextField("");
        topPanel.add(searchField);
        
        JButton btnExport = Theme.createPrimaryButton("Export to CSV");
        topPanel.add(btnExport);

        // Table
        String[] cols = {"Matric No", "Student Name", "Meeting ID", "Meeting Title", "Date", "Time"};
        attendanceTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        attendanceTable = new JTable(attendanceTableModel);
        
        attendanceSorter = new TableRowSorter<>(attendanceTableModel);
        attendanceTable.setRowSorter(attendanceSorter);
        
        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        Theme.styleTable(attendanceTable, scrollPane);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Search filter logic
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    attendanceSorter.setRowFilter(null);
                } else {
                    attendanceSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 0)); // Filter on column 0 (Matric No)
                }
            }
        });
        
        // Export logic
        btnExport.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Specify a file to save");
            fileChooser.setSelectedFile(new File("attendance_export.csv"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                try {
                    repository.exportAttendanceToCSV(fileToSave.getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Export successful!\nSaved to: " + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    public void refreshData() {
        // Analytics
        List<User> users = repository.getAllUsers();
        List<Meeting> meetings = repository.getAllMeetings();
        List<AttendanceRecord> records = repository.getAllAttendanceRecords();
        
        lblTotalUsers.setText("Total Users: " + users.size());
        lblTotalMeetings.setText("Total Meetings: " + meetings.size());
        lblTotalAttendance.setText("Total Attendance Records: " + records.size());
        
        // Meetings Table
        meetingsTableModel.setRowCount(0);
        for(Meeting m : meetings) {
            meetingsTableModel.addRow(new Object[]{
                m.getMeetingId(), m.getTitle(), m.getDate(), m.getTime(), m.getDescription()
            });
        }
        
        // Attendance Table
        attendanceTableModel.setRowCount(0);
        for(AttendanceRecord r : records) {
            User u = repository.getUserByMatricNo(r.getMatricNo());
            Meeting m = repository.getMeetingById(r.getMeetingId());
            
            String studentName = u != null ? u.getFullName() : "Unknown";
            String meetingTitle = m != null ? m.getTitle() : "Unknown";
            
            attendanceTableModel.addRow(new Object[]{
                r.getMatricNo(),
                studentName,
                r.getMeetingId(),
                meetingTitle,
                r.getAttendanceDate(),
                r.getAttendanceTime()
            });
        }
    }
}
