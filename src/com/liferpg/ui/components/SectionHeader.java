package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class SectionHeader extends JPanel {
    public SectionHeader(String title, String subtitle) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10, 4, 12, 4));
        setAlignmentX(LEFT_ALIGNMENT);

        JLabel t = new JLabel(title);
        t.setFont(AppTheme.FONT_LABEL);
        t.setForeground(AppTheme.PRIMARY);
        t.setAlignmentX(LEFT_ALIGNMENT);
        add(t);

        if (subtitle != null && !subtitle.isBlank()) {
            add(Box.createVerticalStrut(4));
            JLabel s = new JLabel(subtitle);
            s.setFont(AppTheme.FONT_BODY);
            s.setForeground(AppTheme.TEXT_MUTED);
            s.setAlignmentX(LEFT_ALIGNMENT);
            add(s);
        }

        int h = (subtitle != null && !subtitle.isBlank()) ? 52 : 32;
        setPreferredSize(new Dimension(400, h));
        setMinimumSize(new Dimension(100, h));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
    }
}
