package com.group7.attendance.ui;

import com.group7.attendance.model.User;
import com.group7.attendance.repository.DataRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginPanel extends JPanel {

    private MainFrame mainFrame;
    private DataRepository repository;

    private JPanel cardPanel;
    private CardLayout cardLayout;

    // Default admin credentials (approved by user)
    private static final String ADMIN_USER = "Izanagi";
    private static final String ADMIN_PASS = "IZANAGIXISAGIBOWEN";

    public LoginPanel(MainFrame mainFrame, DataRepository repository) {
        this.mainFrame = mainFrame;
        this.repository = repository;
        
        setOpaque(false);
        setLayout(new GridBagLayout()); // Center the card

        cardLayout = new CardLayout();
        cardPanel = Theme.createCardPanel();
        cardPanel.setLayout(cardLayout);
        cardPanel.setPreferredSize(new Dimension(450, 550));

        cardPanel.add(createStudentLoginPanel(), "STUDENT_LOGIN");
        cardPanel.add(createStudentRegisterPanel(), "STUDENT_REGISTER");
        cardPanel.add(createAdminLoginPanel(), "ADMIN_LOGIN");

        add(cardPanel);
    }

    private JPanel createStudentLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Title
        gbc.gridy = 0;
        JLabel title = Theme.createLabel("Student Login", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(title, gbc);

        // Subtitle
        gbc.gridy = 1;
        JLabel subtitle = Theme.createLabel("Welcome to Group 7 Attendance System", Theme.FONT_REGULAR, Theme.TEXT_SECONDARY);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(subtitle, gbc);

        // Spacer
        gbc.gridy = 2;
        panel.add(Box.createVerticalStrut(20), gbc);

        // Matric No Field
        gbc.gridy = 3;
        panel.add(Theme.createLabel("Matriculation Number", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        
        gbc.gridy = 4;
        JTextField matricField = Theme.createTextField("");
        panel.add(matricField, gbc);

        // Spacer
        gbc.gridy = 5;
        panel.add(Box.createVerticalStrut(20), gbc);

        // Login Button
        gbc.gridy = 6;
        JButton loginBtn = Theme.createPrimaryButton("Login");
        panel.add(loginBtn, gbc);

        // Navigation Links
        gbc.gridy = 7;
        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        linksPanel.setOpaque(false);
        
        JLabel registerLink = Theme.createLabel("Create Account", Theme.FONT_REGULAR, Theme.ACCENT_PRIMARY);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardPanel, "STUDENT_REGISTER");
            }
        });
        
        JLabel adminLink = Theme.createLabel("Admin Portal", Theme.FONT_REGULAR, Theme.TEXT_SECONDARY);
        adminLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        adminLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardPanel, "ADMIN_LOGIN");
            }
        });

        linksPanel.add(registerLink);
        linksPanel.add(Theme.createLabel("|", Theme.FONT_REGULAR, Theme.BORDER_COLOR));
        linksPanel.add(adminLink);
        
        panel.add(linksPanel, gbc);

        // Action
        loginBtn.addActionListener(e -> {
            String matric = matricField.getText().trim();
            if (matric.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your Matriculation Number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            User u = repository.getUserByMatricNo(matric);
            if (u != null) {
                mainFrame.setCurrentUser(u);
                mainFrame.navigateTo("DASHBOARD");
                matricField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Student not found. Please register first.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createStudentRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0;
        JLabel title = Theme.createLabel("Create Account", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(Box.createVerticalStrut(10), gbc);

        gbc.gridy = 2;
        panel.add(Theme.createLabel("Full Name", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        gbc.gridy = 3;
        JTextField nameField = Theme.createTextField("");
        panel.add(nameField, gbc);

        gbc.gridy = 4;
        panel.add(Theme.createLabel("Matriculation Number", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        gbc.gridy = 5;
        JTextField matricField = Theme.createTextField("");
        panel.add(matricField, gbc);

        gbc.gridy = 6;
        panel.add(Theme.createLabel("Department", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        gbc.gridy = 7;
        JTextField deptField = Theme.createTextField("");
        panel.add(deptField, gbc);

        gbc.gridy = 8;
        panel.add(Box.createVerticalStrut(15), gbc);

        gbc.gridy = 9;
        JButton registerBtn = Theme.createPrimaryButton("Register");
        panel.add(registerBtn, gbc);

        gbc.gridy = 10;
        JLabel backLink = Theme.createLabel("Back to Login", Theme.FONT_REGULAR, Theme.ACCENT_PRIMARY);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLink.setHorizontalAlignment(SwingConstants.CENTER);
        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardPanel, "STUDENT_LOGIN");
            }
        });
        panel.add(backLink, gbc);

        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String matric = matricField.getText().trim();
            String dept = deptField.getText().trim();

            if (name.isEmpty() || matric.isEmpty() || dept.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User newUser = new User(name, matric, dept);
            if (repository.registerUser(newUser)) {
                JOptionPane.showMessageDialog(this, "Registration Successful! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                matricField.setText("");
                deptField.setText("");
                cardLayout.show(cardPanel, "STUDENT_LOGIN");
            } else {
                JOptionPane.showMessageDialog(this, "A student with this Matriculation Number already exists.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createAdminLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0;
        JLabel title = Theme.createLabel("Admin Portal", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(Box.createVerticalStrut(20), gbc);

        gbc.gridy = 2;
        panel.add(Theme.createLabel("Username", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        gbc.gridy = 3;
        JTextField userField = Theme.createTextField("");
        panel.add(userField, gbc);

        gbc.gridy = 4;
        panel.add(Theme.createLabel("Password", Theme.FONT_BOLD, Theme.TEXT_SECONDARY), gbc);
        gbc.gridy = 5;
        JPasswordField passField = Theme.createPasswordField();
        panel.add(passField, gbc);

        gbc.gridy = 6;
        panel.add(Box.createVerticalStrut(20), gbc);

        gbc.gridy = 7;
        JButton loginBtn = Theme.createPrimaryButton("Login as Admin");
        panel.add(loginBtn, gbc);

        gbc.gridy = 8;
        JLabel backLink = Theme.createLabel("Back to Student Portal", Theme.FONT_REGULAR, Theme.TEXT_SECONDARY);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLink.setHorizontalAlignment(SwingConstants.CENTER);
        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardPanel, "STUDENT_LOGIN");
            }
        });
        panel.add(backLink, gbc);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            if (ADMIN_USER.equals(username) && ADMIN_PASS.equals(password)) {
                mainFrame.navigateTo("ADMIN");
                userField.setText("");
                passField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin Credentials.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }
}
