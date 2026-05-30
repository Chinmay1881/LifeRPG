package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class NeonButton extends JButton {
    public enum Variant { PRIMARY, GHOST, DANGER, SECONDARY }

    private final Variant variant;
    private boolean hover;

    public NeonButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(AppTheme.FONT_SUBHEAD);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public static NeonButton primary(String text) {
        return new NeonButton(text, Variant.PRIMARY);
    }

    public static NeonButton ghost(String text) {
        return new NeonButton(text, Variant.GHOST);
    }

    public static NeonButton danger(String text) {
        return new NeonButton(text, Variant.DANGER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int r = 14;

        Color fill;
        Color border;
        Color textColor;

        switch (variant) {
            case PRIMARY -> {
                fill = hover ? AppTheme.PRIMARY.brighter() : AppTheme.PRIMARY;
                border = AppTheme.PRIMARY;
                textColor = Color.BLACK;
            }
            case SECONDARY -> {
                fill = hover ? new Color(120, 70, 220) : AppTheme.SECONDARY;
                border = AppTheme.SECONDARY;
                textColor = Color.WHITE;
            }
            case DANGER -> {
                fill = hover ? AppTheme.DANGER.brighter() : AppTheme.DANGER_DIM;
                border = AppTheme.DANGER;
                textColor = AppTheme.TEXT;
            }
            default -> {
                fill = hover ? AppTheme.SURFACE_HOVER : AppTheme.SURFACE;
                border = AppTheme.BORDER;
                textColor = AppTheme.PRIMARY;
            }
        }

        if (variant == Variant.PRIMARY && hover) {
            g2.setColor(new Color(25, 255, 169, 50));
            g2.fillRoundRect(0, 2, w, h, r, r);
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, r, r);
        g2.setColor(border);
        g2.drawRoundRect(0, 0, w - 2, h - 2, r, r);

        g2.setColor(textColor);
        g2.setFont(getFont().deriveFont(Font.BOLD));
        var fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(Math.max(120, super.getPreferredSize().width), 44);
    }
}
