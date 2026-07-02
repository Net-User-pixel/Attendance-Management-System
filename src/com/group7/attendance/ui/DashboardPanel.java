package com.group7.attendance.ui;

import com.group7.attendance.model.AttendanceRecord;
import com.group7.attendance.model.Meeting;
import com.group7.attendance.repository.DataRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DashboardPanel extends JPanel {

    private MainFrame mainFrame;
    private DataRepository repository;
    
    private JLabel lblWelcome;
    private JLabel lblMatric;
    private JLabel lblDept;
    
    private JTable meetingsTable;
    private DefaultTableModel tableModel;

    public DashboardPanel(MainFrame mainFrame, DataRepository repository) {
        this.mainFrame = mainFrame;
        this.repository = repository;

        setOpaque(false);
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel headerPanel = Theme.createCardPanel();
        headerPanel.setLayout(new BorderLayout());

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        lblWelcome = Theme.createLabel("Welcome, Student", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        lblMatric = Theme.createLabel("Matric No: ", Theme.FONT_REGULAR, Theme.TEXT_SECONDARY);
        lblDept = Theme.createLabel("Department: ", Theme.FONT_REGULAR, Theme.TEXT_SECONDARY);

        infoPanel.add(lblWelcome);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblMatric);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblDept);

        JButton btnLogout = Theme.createPrimaryButton("Logout");
        btnLogout.setPreferredSize(new Dimension(100, 40));
        btnLogout.addActionListener(e -> mainFrame.logout());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(btnLogout);

        headerPanel.add(infoPanel, BorderLayout.CENTER);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createMainContent() {
        JPanel contentPanel = Theme.createCardPanel();
        contentPanel.setLayout(new BorderLayout(10, 10));

        JLabel title = Theme.createLabel("Available Meetings", Theme.FONT_HEADER, Theme.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        contentPanel.add(title, BorderLayout.NORTH);

        String[] cols = {"Meeting ID", "Title", "Date", "Time", "Description"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        meetingsTable = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(meetingsTable);
        Theme.styleTable(meetingsTable, scrollPane);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // Action Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        
        JButton btnMarkAttendance = Theme.createPrimaryButton("Mark Present");
        btnMarkAttendance.addActionListener(e -> markAttendance());
        
        actionPanel.add(btnMarkAttendance);
        contentPanel.add(actionPanel, BorderLayout.SOUTH);

        return contentPanel;
    }

    public void refreshData() {
        if (mainFrame.getCurrentUser() != null) {
            lblWelcome.setText("Welcome, " + mainFrame.getCurrentUser().getFullName());
            lblMatric.setText("Matric No: " + mainFrame.getCurrentUser().getMatricNo());
            lblDept.setText("Department: " + mainFrame.getCurrentUser().getDepartment());
        }

        tableModel.setRowCount(0);
        List<Meeting> meetings = repository.getAllMeetings();
        for (Meeting m : meetings) {
            tableModel.addRow(new Object[]{
                m.getMeetingId(),
                m.getTitle(),
                m.getDate(),
                m.getTime(),
                m.getDescription()
            });
        }
    }

    private void markAttendance() {
        int selectedRow = meetingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a meeting from the table.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String meetingId = (String) tableModel.getValueAt(selectedRow, 0);
        
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm:ss");
        Date now = new Date();
        
        String dateStr = sdfDate.format(now);
        String timeStr = sdfTime.format(now);
        
        String matricNo = mainFrame.getCurrentUser().getMatricNo();

        AttendanceRecord record = new AttendanceRecord(matricNo, meetingId, dateStr, timeStr);
        
        if (repository.markAttendance(record)) {
            JOptionPane.showMessageDialog(this, "Attendance marked successfully for " + meetingId + "\nDate: " + dateStr + "\nTime: " + timeStr, "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "You have already marked attendance for this meeting.", "Already Marked", JOptionPane.ERROR_MESSAGE);
        }
    }
}
