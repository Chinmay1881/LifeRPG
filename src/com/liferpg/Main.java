package com.liferpg;

import com.liferpg.ui.LoginFrame;
import com.liferpg.util.AppTheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            showFatal("Unexpected error:\n" + e.getMessage());
        });

        try {
            AppTheme.installGlobal();
        } catch (Exception e) {
            showFatal("UI setup failed:\n" + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame frame = new LoginFrame();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                frame.toFront();
                frame.requestFocus();
            } catch (Throwable e) {
                e.printStackTrace();
                showFatal("Could not open window:\n" + e.getMessage());
            }
        });
    }

    private static void showFatal(String msg) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        JOptionPane.showMessageDialog(null, msg, "Life RPG", JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
