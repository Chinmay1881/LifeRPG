package com.liferpg.ui;

import com.liferpg.model.DailyStats;
import com.liferpg.service.DailyStatsService;
import com.liferpg.ui.components.GradientPanel;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.ButtonGroup;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsDialog extends JDialog {
    private List<DailyStats> allStats = new ArrayList<>();
    private boolean weekMode = true;
    private final JPanel charts = new JPanel();

    public AnalyticsDialog(java.awt.Frame owner) {
        super(owner, "Analytics", true);
        setSize(600, 680);
        setLocationRelativeTo(owner);

        GradientPanel root = new GradientPanel();
        root.setLayout(new BorderLayout(16, 16));
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("STATS & PROGRESS");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        root.add(title, BorderLayout.NORTH);

        JPanel toggleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toggleWrap.setOpaque(false);
        JRadioButton week = styledRadio("7 days", true);
        JRadioButton month = styledRadio("30 days", false);
        ButtonGroup g = new ButtonGroup();
        g.add(week);
        g.add(month);
        toggleWrap.add(week);
        toggleWrap.add(month);
        week.addActionListener(e -> { weekMode = true; rebuild(); });
        month.addActionListener(e -> { weekMode = false; rebuild(); });

        charts.setLayout(new javax.swing.BoxLayout(charts, javax.swing.BoxLayout.Y_AXIS));
        charts.setOpaque(true);
        charts.setBackground(AppTheme.BG_ELEVATED);
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(toggleWrap, BorderLayout.NORTH);
        body.add(AppTheme.scroll(charts), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);

        new Thread(() -> {
            try {
                allStats = DailyStatsService.getAllSnapshots();
                javax.swing.SwingUtilities.invokeLater(this::rebuild);
            } catch (Exception ex) {
                UIHelper.toast(this, ex.getMessage());
            }
        }).start();
    }

    private static JRadioButton styledRadio(String text, boolean selected) {
        JRadioButton r = new JRadioButton(text, selected);
        AppTheme.styleRadio(r);
        return r;
    }

    private List<DailyStats> filtered() {
        int n = weekMode ? 7 : 30;
        if (allStats.size() <= n) return allStats;
        return allStats.subList(allStats.size() - n, allStats.size());
    }

    private void rebuild() {
        charts.removeAll();
        List<DailyStats> data = filtered();
        if (data.isEmpty()) {
            charts.add(UIHelper.muted("Log habits to build your analytics history."));
        } else {
            addChart("Strength", data, AppTheme.DANGER, d -> d.strength);
            addChart("Discipline", data, AppTheme.WARNING, d -> d.discipline);
            addChart("Focus", data, AppTheme.SECONDARY, d -> d.focus);
            addChart("Health", data, AppTheme.PRIMARY, d -> d.health);
            addChart("Skills", data, new Color(0xE040FB), d -> d.skills);
            addChart("Charisma", data, new Color(0xFF6090), d -> d.charisma);
            addChart("Calm", data, new Color(0x40C4FF), d -> d.calm);
        }
        charts.revalidate();
        charts.repaint();
    }

    private void addChart(String title, List<DailyStats> data, Color color,
                          java.util.function.ToIntFunction<DailyStats> fn) {
        RoundedPanel card = AppTheme.glassCard();
        card.setLayout(new BorderLayout(0, 10));
        JLabel lbl = new JLabel(title);
        lbl.setFont(AppTheme.FONT_SUBHEAD);
        lbl.setForeground(color);
        lbl.setOpaque(false);
        card.add(lbl, BorderLayout.NORTH);
        card.add(new LineChartPanel(data, o -> fn.applyAsInt((DailyStats) o), color), BorderLayout.CENTER);
        charts.add(card);
        charts.add(javax.swing.Box.createVerticalStrut(12));
    }
}
