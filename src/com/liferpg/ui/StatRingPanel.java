package com.liferpg.ui;

import com.liferpg.util.AppTheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class StatRingPanel extends JPanel {
    public StatRingPanel(String name, double value) {
        setLayout(new BorderLayout(8, 4));
        setBackground(AppTheme.CARD_LIGHT);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel title = new JLabel(name);
        title.setForeground(AppTheme.TEXT);
        title.setFont(AppTheme.BODY.deriveFont(java.awt.Font.BOLD, 16f));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.round(Math.min(100, Math.max(0, value))));
        bar.setStringPainted(false);
        bar.setForeground(AppTheme.PRIMARY);
        bar.setBackground(new java.awt.Color(255, 255, 255, 50));
        bar.setBorderPainted(false);

        JLabel lvl = new JLabel("Lvl " + (int) value);
        lvl.setForeground(AppTheme.PRIMARY);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(lvl, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(bar, BorderLayout.CENTER);
    }
}
