package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class NeonProgressBar extends JPanel {
    private double progress;
    private final int height;

    public NeonProgressBar(int height) {
        this.height = height;
        setOpaque(false);
    }

    public void setProgress(double p) {
        this.progress = Math.max(0, Math.min(1, p));
        repaint();
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(400, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int r = h / 2;

        g2.setColor(AppTheme.BG_ELEVATED);
        g2.fillRoundRect(0, 0, w, h, r, r);

        int fw = (int) (w * progress);
        if (fw > 4) {
            g2.setPaint(new LinearGradientPaint(0, 0, fw, 0,
                    new float[]{0f, 1f},
                    new Color[]{AppTheme.PRIMARY_DIM, AppTheme.PRIMARY}));
            g2.fillRoundRect(0, 0, fw, h, r, r);

            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillRoundRect(2, 2, fw - 4, h / 2 - 2, r, r);
        }
        g2.dispose();
    }
}
