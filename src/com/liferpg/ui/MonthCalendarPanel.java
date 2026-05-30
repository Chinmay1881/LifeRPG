package com.liferpg.ui;

import com.liferpg.util.AppTheme;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Consumer;

public class MonthCalendarPanel extends JPanel {
    private YearMonth month = YearMonth.now();
    private LocalDate selected = LocalDate.now();
    private final Consumer<LocalDate> onSelect;
    private final JLabel monthLabel = new JLabel();
    private final JPanel daysGrid = new JPanel(new java.awt.GridLayout(0, 7, 6, 6));

    public MonthCalendarPanel(Consumer<LocalDate> onSelect) {
        this.onSelect = onSelect;
        setOpaque(false);
        setLayout(new java.awt.BorderLayout(10, 10));

        JPanel nav = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 16, 0));
        nav.setOpaque(false);
        CalNavButton prev = new CalNavButton("‹");
        CalNavButton next = new CalNavButton("›");
        monthLabel.setForeground(AppTheme.TEXT);
        monthLabel.setFont(AppTheme.FONT_HEADING);
        prev.addActionListener(e -> { month = month.minusMonths(1); rebuild(); });
        next.addActionListener(e -> { month = month.plusMonths(1); rebuild(); });
        nav.add(prev);
        nav.add(monthLabel);
        nav.add(next);

        daysGrid.setOpaque(false);
        add(nav, java.awt.BorderLayout.NORTH);
        add(daysGrid, java.awt.BorderLayout.CENTER);
        rebuild();
    }

    private void rebuild() {
        daysGrid.removeAll();
        monthLabel.setText(month.getMonth() + "  " + month.getYear());

        for (String h : new String[]{"S", "M", "T", "W", "T", "F", "S"}) {
            JLabel lbl = new JLabel(h, JLabel.CENTER);
            lbl.setFont(AppTheme.FONT_LABEL);
            lbl.setForeground(AppTheme.TEXT_DIM);
            daysGrid.add(lbl);
        }

        LocalDate first = month.atDay(1);
        int startDow = first.getDayOfWeek().getValue() % 7;
        for (int i = 0; i < startDow; i++) daysGrid.add(new JLabel(""));

        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            LocalDate date = month.atDay(d);
            daysGrid.add(new DayCell(date, date.equals(selected), date.equals(LocalDate.now()), () -> {
                selected = date;
                if (onSelect != null) onSelect.accept(date);
                rebuild();
            }));
        }
        daysGrid.revalidate();
        daysGrid.repaint();
    }

    private static class CalNavButton extends JButton {
        CalNavButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setForeground(AppTheme.PRIMARY);
            setFont(AppTheme.FONT_HEADING);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    private static class DayCell extends JPanel {
        private final LocalDate date;
        private final boolean selected;
        private final boolean today;
        private final Runnable onClick;
        private boolean hover;

        DayCell(LocalDate date, boolean selected, boolean today, Runnable onClick) {
            this.date = date;
            this.selected = selected;
            this.today = today;
            this.onClick = onClick;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(date.toString());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 2;
            int h = getHeight() - 2;

            if (selected) {
                g2.setColor(AppTheme.PRIMARY);
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(Color.BLACK);
            } else if (today) {
                g2.setColor(new Color(25, 255, 169, 40));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(AppTheme.PRIMARY);
            } else if (hover) {
                g2.setColor(AppTheme.SURFACE_HOVER);
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(AppTheme.TEXT);
            } else {
                g2.setColor(AppTheme.TEXT_MUTED);
            }

            g2.setFont(AppTheme.FONT_BODY.deriveFont(selected ? Font.BOLD : Font.PLAIN));
            String t = String.valueOf(date.getDayOfMonth());
            var fm = g2.getFontMetrics();
            g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h + fm.getAscent()) / 2 - 2);
            g2.dispose();
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            return new java.awt.Dimension(40, 36);
        }
    }
}
