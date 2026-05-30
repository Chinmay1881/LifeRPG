package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Dark minimal scrollbar — avoids broken Windows default chrome. */
public class FlatScrollBarUI extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
        trackColor = AppTheme.BG_ELEVATED;
        thumbColor = AppTheme.SURFACE_HOVER;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return arrow(orientation, true);
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return arrow(orientation, false);
    }

    private static JButton arrow(int orientation, boolean down) {
        return new BasicArrowButton(
                down ? BasicArrowButton.SOUTH : BasicArrowButton.NORTH,
                AppTheme.SURFACE,
                AppTheme.SURFACE,
                AppTheme.SURFACE_HOVER,
                AppTheme.TEXT_DIM) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(10, 10);
            }
        };
    }

    protected void paintTrack(Graphics g, JComponent c) {
        g.setColor(trackColor);
        g.fillRect(0, 0, c.getWidth(), c.getHeight());
    }

    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
        g.setColor(thumbColor);
        int pad = 2;
        if (scrollbar.getOrientation() == VERTICAL) {
            g.fillRoundRect(thumbBounds.x + pad, thumbBounds.y,
                    thumbBounds.width - pad * 2, thumbBounds.height, 8, 8);
        } else {
            g.fillRoundRect(thumbBounds.x, thumbBounds.y + pad,
                    thumbBounds.width, thumbBounds.height - pad * 2, 8, 8);
        }
    }
}
