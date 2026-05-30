package com.liferpg.ui;

import com.liferpg.service.LogService;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.PageShell;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class CalendarPanel extends JPanel {
    private final JTextArea summary = AppTheme.createTextArea(10);
    private final MonthCalendarPanel calendar;
    private LocalDate selected = LocalDate.now();

    public CalendarPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        PageShell shell = new PageShell("History", "Logs & journal by day");

        NeonButton statsBtn = NeonButton.primary("Analytics");
        statsBtn.addActionListener(e ->
                new AnalyticsDialog((java.awt.Frame) getTopLevelAncestor()).setVisible(true));
        shell.addHeaderActions(statsBtn);

        calendar = new MonthCalendarPanel(date -> {
            selected = date;
            loadLog();
        });

        RoundedPanel calWrap = AppTheme.glassCard();
        calWrap.setLayout(new BorderLayout());
        calWrap.add(calendar, BorderLayout.CENTER);
        shell.addBlock(calWrap);

        summary.setEditable(false);
        summary.setFocusable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setFont(AppTheme.FONT_BODY);

        RoundedPanel sumWrap = AppTheme.accentCard();
        sumWrap.setLayout(new BorderLayout(0, 10));
        JLabel sumTitle = new JLabel("DAY SUMMARY");
        sumTitle.setFont(AppTheme.FONT_LABEL);
        sumTitle.setForeground(AppTheme.PRIMARY);
        sumTitle.setOpaque(false);

        var sumScroll = UIHelper.scroll(summary);
        sumScroll.setPreferredSize(new Dimension(400, 200));
        sumWrap.add(sumTitle, BorderLayout.NORTH);
        sumWrap.add(sumScroll, BorderLayout.CENTER);
        shell.addBlock(sumWrap);

        add(shell, BorderLayout.CENTER);
        loadLog();
    }

    private void loadLog() {
        String dateKey = selected.getYear() + "-" + selected.getMonthValue() + "-" + selected.getDayOfMonth();
        new Thread(() -> {
            try {
                Map<String, Object> log = LogService.getLog(dateKey);
                @SuppressWarnings("unchecked")
                List<String> done = (List<String>) log.get("done");
                @SuppressWarnings("unchecked")
                List<String> bad = (List<String>) log.get("bad");
                String journal = (String) log.get("journal");

                String text = "Date: " + selected.getDayOfMonth() + " / " + selected.getMonthValue()
                        + " / " + selected.getYear() + "\n\n"
                        + "COMPLETED QUESTS\n"
                        + formatList(done) + "\n\n"
                        + "BAD HABITS\n"
                        + formatList(bad) + "\n\n"
                        + "JOURNAL\n"
                        + (journal != null && !journal.isEmpty() ? journal : "(no entry)");

                javax.swing.SwingUtilities.invokeLater(() -> {
                    summary.setText(text);
                    summary.setCaretPosition(0);
                });
            } catch (Exception ex) {
                javax.swing.SwingUtilities.invokeLater(() ->
                        summary.setText("Error loading log:\n" + ex.getMessage()));
            }
        }).start();
    }

    private static String formatList(List<String> list) {
        if (list == null || list.isEmpty()) return "  (none)";
        StringBuilder sb = new StringBuilder();
        for (String s : list) sb.append("  • ").append(s).append("\n");
        return sb.toString().trim();
    }
}
