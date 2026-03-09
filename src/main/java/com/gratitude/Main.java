package com.gratitude;

import com.gratitude.service.JournalService;
import com.gratitude.ui.MainWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // fallback to default
        }

        SwingUtilities.invokeLater(() -> {
            JournalService service = new JournalService();
            MainWindow window = new MainWindow(service);
            window.setVisible(true);
        });
    }
}
