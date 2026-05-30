package com.liferpg.ui.components;

import com.liferpg.model.Habit;
import com.liferpg.util.AppTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class HabitCard extends JPanel {
    private final Habit habit;
    private boolean hover;
    private Runnable onClick;

    public HabitCard(Habit habit) {
        this.habit = habit;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setLayout(new BorderLayout());
        LayoutKit.stretch(this, 96);

        JPanel inner = new JPanel(new BorderLayout(16, 0));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel name = new JLabel(habit.name);
        name.setFont(AppTheme.FONT_BODY.deriveFont(java.awt.Font.BOLD, 15f));
        name.setForeground(AppTheme.TEXT);
        name.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tag = new JLabel(habit.positive ? "QUEST" : "DEBUFF");
        tag.setFont(AppTheme.FONT_LABEL);
        tag.setForeground(habit.positive ? AppTheme.PRIMARY : AppTheme.DANGER);
        tag.setBorder(new EmptyBorder(6, 0, 0, 0));
        tag.setAlignmentX(LEFT_ALIGNMENT);

        left.add(name);
        left.add(tag);

        JLabel action = new JLabel(habit.positive ? "✓" : "!");
        action.setFont(AppTheme.FONT_HEADING);
        action.setForeground(habit.positive ? AppTheme.PRIMARY : AppTheme.DANGER);
        action.setOpaque(false);

        inner.add(left, BorderLayout.CENTER);
        inner.add(action, BorderLayout.EAST);
        add(inner, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null) onClick.run();
            }
        });
    }

    public void setOnClick(Runnable r) { this.onClick = r; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth() - 1;
        int h = getHeight() - 1;
        Color base = habit.positive ? new Color(18, 42, 38) : new Color(42, 18, 28);
        if (hover) base = base.brighter();

        g2.setColor(base);
        g2.fillRoundRect(0, 0, w, h, 16, 16);

        Color border = habit.positive
                ? new Color(25, 255, 169, hover ? 120 : 60)
                : new Color(255, 77, 109, hover ? 120 : 60);
        g2.setColor(border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
        g2.dispose();
        super.paintComponent(g);
    }
}
