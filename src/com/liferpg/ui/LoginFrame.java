package com.liferpg.ui;

import com.liferpg.db.SchemaBootstrap;
import com.liferpg.service.AuthService;
import com.liferpg.service.DailyStatsService;
import com.liferpg.service.StatsService;
import com.liferpg.ui.components.GradientPanel;
import com.liferpg.ui.components.ModernField;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField(28);
    private final JPasswordField passwordField = new JPasswordField(28);
    private final JLabel statusLabel = new JLabel("Connecting to database...", JLabel.CENTER);
    private final NeonButton actionBtn = NeonButton.primary("ENTER GAME");
    private final NeonButton toggleBtn = NeonButton.ghost("Create account");
    private boolean loginMode = true;
    private boolean dbReady = false;

    public LoginFrame() {
        super("Life RPG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(440, 580));
        setSize(480, 640);
        setLocationRelativeTo(null);

        GradientPanel bg = new GradientPanel();
        bg.setLayout(new GridBagLayout());

        RoundedPanel card = AppTheme.accentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(400, 480));

        JLabel badge = new JLabel("LEVEL UP YOUR LIFE");
        badge.setFont(AppTheme.FONT_LABEL);
        badge.setForeground(AppTheme.SECONDARY);
        badge.setAlignmentX(0.5f);

        JLabel title = new JLabel("LIFE RPG");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        title.setAlignmentX(0.5f);

        JLabel sub = new JLabel("<html><center>Track quests · Build stats · Main character mode</center></html>");
        sub.setFont(AppTheme.FONT_SMALL);
        sub.setForeground(AppTheme.TEXT_MUTED);
        sub.setAlignmentX(0.5f);

        statusLabel.setFont(AppTheme.FONT_SMALL);
        statusLabel.setForeground(AppTheme.WARNING);
        statusLabel.setAlignmentX(0.5f);

        ModernField.style(emailField);
        ModernField.style(passwordField);
        passwordField.setEchoChar('\u2022');

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setAlignmentX(0.5f);
        fields.setMaximumSize(new Dimension(340, 200));
        fields.add(ModernField.labeled("Email", emailField));
        fields.add(Box.createVerticalStrut(14));
        fields.add(ModernField.labeled("Password", passwordField));

        actionBtn.setAlignmentX(0.5f);
        actionBtn.setMaximumSize(new Dimension(320, 48));
        actionBtn.setEnabled(false);
        actionBtn.addActionListener(e -> handleAuth());

        toggleBtn.setAlignmentX(0.5f);
        toggleBtn.setMaximumSize(new Dimension(320, 40));
        toggleBtn.setEnabled(false);
        toggleBtn.addActionListener(e -> {
            loginMode = !loginMode;
            actionBtn.setText(loginMode ? "ENTER GAME" : "CREATE ACCOUNT");
            toggleBtn.setText(loginMode ? "Create account" : "Already have account?");
        });

        card.add(badge);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(sub);
        card.add(Box.createVerticalStrut(12));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(fields);
        card.add(Box.createVerticalStrut(24));
        card.add(actionBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(toggleBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(32, 32, 32, 32);
        bg.add(card, gbc);

        setContentPane(bg);
        initDatabaseAsync();
    }

    private void initDatabaseAsync() {
        new Thread(() -> {
            try {
                SchemaBootstrap.ensureSchema();
                SwingUtilities.invokeLater(() -> {
                    dbReady = true;
                    statusLabel.setText("Ready — sign in to play");
                    statusLabel.setForeground(AppTheme.PRIMARY);
                    actionBtn.setEnabled(true);
                    toggleBtn.setEnabled(true);
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("<html><center>Database error:<br>" + ex.getMessage() + "</center></html>");
                    statusLabel.setForeground(AppTheme.DANGER);
                    actionBtn.setEnabled(false);
                });
            }
        }, "db-init").start();
    }

    private void handleAuth() {
        if (!dbReady) {
            UIHelper.toast(this, "Still connecting to database…");
            return;
        }

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            UIHelper.toast(this, "Enter email and password");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            UIHelper.toast(this, "Enter a valid email");
            return;
        }

        actionBtn.setEnabled(false);
        statusLabel.setText("Please wait…");
        statusLabel.setForeground(AppTheme.TEXT_MUTED);

        new Thread(() -> {
            String result = loginMode
                    ? AuthService.login(email, password)
                    : AuthService.signUp(email, password);

            SwingUtilities.invokeLater(() -> {
                actionBtn.setEnabled(true);
                if ("success".equals(result)) {
                    if (loginMode) {
                        try {
                            DailyStatsService.ensureTodaySnapshot(StatsService.loadStatsAsIntMap());
                        } catch (Exception ex) {
                            statusLabel.setText("Login OK but sync failed: " + ex.getMessage());
                            statusLabel.setForeground(AppTheme.DANGER);
                            return;
                        }
                        setVisible(false);
                        dispose();
                        MainFrame main = new MainFrame();
                        main.setLocationRelativeTo(null);
                        main.setVisible(true);
                        main.toFront();
                    } else {
                        UIHelper.toast(this, "Account created — log in now.");
                        loginMode = true;
                        actionBtn.setText("ENTER GAME");
                        toggleBtn.setText("Create account");
                        statusLabel.setText("Ready — sign in to play");
                        statusLabel.setForeground(AppTheme.PRIMARY);
                    }
                } else {
                    statusLabel.setText(result);
                    statusLabel.setForeground(AppTheme.DANGER);
                }
            });
        }, "auth").start();
    }
}
