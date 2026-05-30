package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Mesh gradient background — must stay non-opaque and call super to paint children. */
public class GradientPanel extends JPanel {
    public GradientPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            g2.dispose();
            super.paintComponent(g);
            return;
        }

        g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 0.5f, 1f},
                new Color[]{AppTheme.BG_DEEP, AppTheme.BG, AppTheme.BG_ELEVATED},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fillRect(0, 0, w, h);

        g2.setPaint(new RadialGradientPaint(w * 0.85f, h * 0.1f, w * 0.45f,
                new float[]{0f, 1f},
                new Color[]{new Color(155, 91, 255, 40), new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, w, h);

        g2.setPaint(new RadialGradientPaint(w * 0.1f, h * 0.85f, w * 0.5f,
                new float[]{0f, 1f},
                new Color[]{new Color(25, 255, 169, 28), new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, w, h);
        g2.dispose();

        super.paintComponent(g);
    }
}
