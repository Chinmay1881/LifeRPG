package com.liferpg.ui.components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Fixes BoxLayout clipping and full-width alignment in scrollable pages. */
public final class LayoutKit {
    private LayoutKit() {}

    public static final float ALIGN_LEFT = 0.0f;

    /** Full-width row for vertical BoxLayout — prevents centered/narrow children. */
    public static JPanel row(JComponent child) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setAlignmentX(ALIGN_LEFT);

        child.setAlignmentX(ALIGN_LEFT);
        int h = preferredHeight(child);
        Dimension size = new Dimension(Integer.MAX_VALUE, h);
        wrap.setPreferredSize(new Dimension(10, h));
        wrap.setMinimumSize(new Dimension(10, h));
        wrap.setMaximumSize(size);
        child.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        child.setMinimumSize(new Dimension(10, h));

        wrap.add(child, BorderLayout.CENTER);
        return wrap;
    }

    /** Row that grows with child preferred height (cards, panels). */
    public static JPanel rowGrow(JComponent child) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setAlignmentX(ALIGN_LEFT);
        child.setAlignmentX(ALIGN_LEFT);

        int h = preferredHeight(child);
        Dimension max = new Dimension(Integer.MAX_VALUE, h);
        wrap.setMaximumSize(max);
        wrap.setPreferredSize(new Dimension(10, h));
        wrap.setMinimumSize(new Dimension(10, Math.min(h, 40)));
        child.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));

        wrap.add(child, BorderLayout.CENTER);
        return wrap;
    }

    public static void stretch(JComponent c, int height) {
        c.setAlignmentX(ALIGN_LEFT);
        Dimension d = new Dimension(Integer.MAX_VALUE, height);
        c.setPreferredSize(new Dimension(400, height));
        c.setMinimumSize(new Dimension(100, height));
        c.setMaximumSize(d);
    }

    public static Component vGap(int px) {
        return Box.createVerticalStrut(px);
    }

    private static int preferredHeight(JComponent c) {
        Dimension p = c.getPreferredSize();
        Dimension m = c.getMinimumSize();
        int h = Math.max(p.height, m.height);
        if (h <= 0) {
            h = c.getFontMetrics(c.getFont()).getHeight() + 16;
        }
        return h + 4;
    }
}
