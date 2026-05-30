package com.liferpg.ui;

import com.liferpg.util.AppTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.function.ToIntFunction;

public class LineChartPanel extends JPanel {
    private final List<?> data;
    private final ToIntFunction<Object> valueFn;
    private final Color lineColor;

    public LineChartPanel(List<?> data, ToIntFunction<Object> valueFn, Color lineColor) {
        this.data = data;
        this.valueFn = valueFn;
        this.lineColor = lineColor;
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(400, 160));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth() - 40;
        int h = getHeight() - 30;
        int ox = 30;
        int oy = 10;

        int max = 1;
        int[] vals = new int[data.size()];
        for (int i = 0; i < data.size(); i++) {
            vals[i] = valueFn.applyAsInt(data.get(i));
            max = Math.max(max, vals[i]);
        }

        g2.setColor(new Color(255, 255, 255, 18));
        for (int i = 0; i <= 4; i++) {
            int y = oy + h - (h * i / 4);
            g2.drawLine(ox, y, ox + w, y);
        }

        int[] xPoints = new int[vals.length];
        int[] yPoints = new int[vals.length];
        for (int i = 0; i < vals.length; i++) {
            xPoints[i] = ox + (vals.length == 1 ? w / 2 : (w * i / (vals.length - 1)));
            yPoints[i] = oy + h - (int) ((vals[i] / (double) max) * h);
        }

        g2.setColor(new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 40));
        g2.fillPolygon(xPoints, new int[]{oy + h, oy + h, yPoints[yPoints.length - 1],
                yPoints[0]}, 4);

        g2.setColor(lineColor);
        g2.setStroke(new BasicStroke(2.5f));
        for (int i = 1; i < vals.length; i++) {
            g2.drawLine(xPoints[i - 1], yPoints[i - 1], xPoints[i], yPoints[i]);
        }

        g2.setColor(lineColor);
        for (int i = 0; i < vals.length; i++) {
            g2.fillOval(xPoints[i] - 4, yPoints[i] - 4, 8, 8);
        }

        g2.dispose();
    }
}
