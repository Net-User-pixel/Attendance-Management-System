package com.group7.attendance;

import com.group7.attendance.ui.MainFrame;
import com.group7.attendance.ui.Theme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Run UI initialization on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            Theme.setupLookAndFeel();
            
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
