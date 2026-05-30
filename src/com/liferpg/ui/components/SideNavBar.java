package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SideNavBar extends JPanel {
    private final List<NavItem> items = new ArrayList<>();
    private int selected = 0;
    private IntConsumer onSelect;

    public SideNavBar() {
        setOpaque(false);
        setPreferredSize(new Dimension(88, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 10, 16, 10));
    }

    public void setOnSelect(IntConsumer c) { this.onSelect = c; }

    public void addItem(String icon, String label) {
        NavItem item = new NavItem(icon, label, items.size());
        items.add(item);
        add(item);
        add(Box.createVerticalStrut(6));
    }

    public void selectTab(int index) {
        selected = index;
        for (NavItem i : items) i.setActive(i.index == index);
        repaint();
    }

    private class NavItem extends JPanel {
        private final int index;
        private boolean hover;
        private boolean sel;

        NavItem(String icon, String label, int index) {
            this.index = index;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setLayout(new java.awt.BorderLayout(0, 4));
            setMaximumSize(new Dimension(72, 64));
            setPreferredSize(new Dimension(72, 64));

            JLabel ic = new JLabel(icon, JLabel.CENTER);
            ic.setFont(ic.getFont().deriveFont(22f));
            ic.setForeground(AppTheme.TEXT_MUTED);

            JLabel lb = new JLabel(label, JLabel.CENTER);
            lb.setFont(AppTheme.FONT_SMALL);
            lb.setForeground(AppTheme.TEXT_DIM);

            add(ic, java.awt.BorderLayout.CENTER);
            add(lb, java.awt.BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectTab(index);
                    if (onSelect != null) onSelect.accept(index);
                }
            });
        }

        void setActive(boolean s) {
            this.sel = s;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (sel) {
                g2.setColor(new Color(25, 255, 169, 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(AppTheme.BORDER_STRONG);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            } else if (hover) {
                g2.setColor(AppTheme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
