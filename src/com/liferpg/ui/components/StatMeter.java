package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class StatMeter extends JPanel {
    public StatMeter(String name, double value) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(4, 2, 8, 2));
        LayoutKit.stretch(this, 72);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 4, 0, 4));

        JLabel n = new JLabel(name);
        n.setFont(AppTheme.FONT_BODY.deriveFont(java.awt.Font.BOLD, 14f));
        n.setForeground(AppTheme.TEXT);
        n.setOpaque(false);

        JLabel lvl = new JLabel("LV " + (int) value);
        lvl.setFont(AppTheme.FONT_LABEL);
        lvl.setForeground(AppTheme.PRIMARY);
        lvl.setOpaque(false);

        top.add(n, BorderLayout.WEST);
        top.add(lvl, BorderLayout.EAST);

        JPanel barWrap = new JPanel(new BorderLayout());
        barWrap.setOpaque(false);
        barWrap.setBorder(new EmptyBorder(0, 4, 0, 4));
        barWrap.setPreferredSize(new Dimension(10, 12));
        barWrap.add(new MeterBar(value), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(barWrap, BorderLayout.CENTER);
    }

    private static class MeterBar extends JPanel {
        private final double v;

        MeterBar(double v) {
            this.v = v;
            setOpaque(false);
            setPreferredSize(new Dimension(10, 10));
            setMinimumSize(new Dimension(50, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = Math.max(1, getWidth());
            int h = 10;
            g2.setColor(AppTheme.BG_ELEVATED);
            g2.fillRoundRect(0, 0, w, h, h, h);
            int fw = (int) (w * Math.min(1, v / 100.0));
            if (fw > 0) {
                g2.setPaint(new LinearGradientPaint(0, 0, fw, 0,
                        new float[]{0, 1},
                        new Color[]{AppTheme.SECONDARY, AppTheme.PRIMARY}));
                g2.fillRoundRect(0, 0, fw, h, h, h);
            }
            g2.dispose();
        }
    }
}
