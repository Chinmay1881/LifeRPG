package com.liferpg.ui.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class RoundedPanel extends JPanel {
    private Color fill;
    private Color borderColor;
    private Color glowColor;
    private int radius = 16;
    private int borderWidth = 0;
    private Insets padding = new Insets(0, 0, 0, 0);

    public RoundedPanel(Color fill, int radius) {
        this.fill = fill;
        this.radius = radius;
        setOpaque(false);
    }

    public void setBorderColor(Color c) { this.borderColor = c; }
    public void setBorderWidth(int w) { this.borderWidth = w; }
    public void setGlowColor(Color c) { this.glowColor = c; }
    public void setPadding(Insets p) {
        this.padding = p;
        setBorder(new EmptyBorder(p));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth() - 1;
        int h = getHeight() - 1;

        if (glowColor != null) {
            g2.setColor(glowColor);
            g2.fillRoundRect(2, 4, w - 4, h - 4, radius + 4, radius + 4);
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w, h, radius, radius);

        if (borderColor != null && borderWidth > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new java.awt.BasicStroke(borderWidth));
            g2.drawRoundRect(borderWidth / 2, borderWidth / 2,
                    w - borderWidth, h - borderWidth, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
