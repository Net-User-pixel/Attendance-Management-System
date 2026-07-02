package com.group7.attendance.ui;

import com.group7.attendance.model.User;
import com.group7.attendance.repository.DataRepository;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    private DataRepository repository;
    private User currentUser;
    
    // Panels
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private AdminPanel adminPanel;

    public MainFrame() {
        repository = new DataRepository();
        
        setTitle("Group 7 Attendance Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);
        
        initPanels();
        
        add(mainPanel);
    }

    private void initPanels() {
        loginPanel = new LoginPanel(this, repository);
        dashboardPanel = new DashboardPanel(this, repository);
        adminPanel = new AdminPanel(this, repository);
        
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(dashboardPanel, "DASHBOARD");
        mainPanel.add(adminPanel, "ADMIN");
        
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void navigateTo(String panelName) {
        if ("DASHBOARD".equals(panelName)) {
            dashboardPanel.refreshData();
        } else if ("ADMIN".equals(panelName)) {
            adminPanel.refreshData();
        }
        cardLayout.show(mainPanel, panelName);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }
    
    public void logout() {
        this.currentUser = null;
        navigateTo("LOGIN");
    }
}
