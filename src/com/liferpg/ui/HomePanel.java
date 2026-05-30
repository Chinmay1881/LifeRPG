package com.liferpg.ui;

import com.liferpg.model.Habit;
import com.liferpg.service.HabitsService;
import com.liferpg.service.LogService;
import com.liferpg.service.PlayerService;
import com.liferpg.service.StatsService;
import com.liferpg.ui.components.HabitCard;
import com.liferpg.ui.components.LayoutKit;
import com.liferpg.ui.components.NeonProgressBar;
import com.liferpg.ui.components.PageShell;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.ui.components.SectionHeader;
import com.liferpg.util.AppTheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class HomePanel extends JPanel {
    private final PageShell shell = new PageShell("Today", "Your daily quest board");
    private final JLabel levelLabel = new JLabel();
    private final JLabel xpLabel = new JLabel();
    private final NeonProgressBar xpBar = new NeonProgressBar(14);
    private Runnable onDataChange;

    public HomePanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        add(shell, BorderLayout.CENTER);
        refresh();
    }

    public void setOnDataChange(Runnable r) { this.onDataChange = r; }

    public void refresh() {
        shell.getBody().removeAll();

        LocalDate d = LocalDate.now();
        RoundedPanel hero = AppTheme.accentCard();
        hero.setLayout(new BorderLayout(16, 0));

        JPanel dateSide = new JPanel();
        dateSide.setOpaque(false);
        dateSide.setLayout(new javax.swing.BoxLayout(dateSide, javax.swing.BoxLayout.Y_AXIS));
        JLabel day = new JLabel(d.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase());
        day.setFont(AppTheme.FONT_DISPLAY.deriveFont(28f));
        day.setForeground(AppTheme.PRIMARY);
        JLabel date = new JLabel(d.getDayOfMonth() + " / " + d.getMonthValue() + " / " + d.getYear());
        date.setFont(AppTheme.FONT_BODY);
        date.setForeground(AppTheme.TEXT_MUTED);
        dateSide.add(day);
        dateSide.add(date);

        JPanel xpSide = new JPanel(new BorderLayout(0, 8));
        xpSide.setOpaque(false);
        levelLabel.setFont(AppTheme.FONT_SUBHEAD);
        levelLabel.setForeground(AppTheme.PRIMARY);
        xpLabel.setFont(AppTheme.FONT_BODY);
        xpLabel.setForeground(AppTheme.TEXT);
        xpSide.add(levelLabel, BorderLayout.NORTH);
        xpSide.add(xpBar, BorderLayout.CENTER);
        xpSide.add(xpLabel, BorderLayout.SOUTH);

        hero.add(dateSide, BorderLayout.WEST);
        hero.add(xpSide, BorderLayout.CENTER);
        LayoutKit.stretch(hero, 118);
        shell.addBlock(hero);

        shell.addBlock(new SectionHeader("DAILY QUESTS", "Tap to log — undo available"));

        try {
            StatsService.decay();
            updateXp();
            List<Habit> habits = HabitsService.load();
            for (Habit h : habits) {
                HabitCard card = new HabitCard(h);
                card.setOnClick(() -> logHabit(h));
                shell.addBlock(card);
            }
            if (habits.isEmpty()) {
                shell.addBlock(UIHelper.muted("No quests yet — add habits in Settings."));
            }
        } catch (Exception ex) {
            shell.addBlock(UIHelper.muted("Error: " + ex.getMessage()));
        }

        shell.revalidate();
        shell.repaint();
    }

    private void updateXp() throws Exception {
        int xp = PlayerService.getXP();
        int level = PlayerService.getLevel();
        levelLabel.setText("LEVEL " + level);
        xpBar.setProgress(PlayerService.getXpProgress());
        xpLabel.setText(xp + " / " + PlayerService.getXpCap() + " XP");
    }

    private void logHabit(Habit h) {
        new Thread(() -> {
            try {
                StatsService.apply(h.effects, h.positive);
                LogService.appendHabit(h.name, h.positive);
                int xpGain = 0;
                for (int v : h.effects.values()) {
                    if (v == 1) xpGain += h.positive ? 5 : 1;
                    if (v == 2) xpGain += h.positive ? 10 : 2;
                    if (v == 3) xpGain += h.positive ? 15 : 3;
                }
                boolean levelUp = PlayerService.addXP(xpGain);
                final int gained = xpGain;

                SwingUtilities.invokeLater(() -> {
                    refresh();
                    if (onDataChange != null) onDataChange.run();
                    if (UIHelper.confirm(HomePanel.this, "Quest logged",
                            (h.positive ? "Quest complete: " : "Debuff logged: ") + h.name
                                    + " (+" + gained + " XP)\n\nUndo this action?")) {
                        undoHabit(h, gained);
                    }
                    if (levelUp) {
                        try {
                            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
                            new LevelUpDialog(owner, PlayerService.getLevel()).setVisible(true);
                        } catch (Exception ignored) {}
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> UIHelper.toast(this, ex.getMessage()));
            }
        }).start();
    }

    private void undoHabit(Habit h, int xpGain) {
        new Thread(() -> {
            try {
                StatsService.apply(h.effects, !h.positive);
                PlayerService.addXP(-xpGain);
                LogService.removeHabit(h.name, h.positive);
                SwingUtilities.invokeLater(() -> {
                    refresh();
                    if (onDataChange != null) onDataChange.run();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> UIHelper.toast(this, ex.getMessage()));
            }
        }).start();
    }
}
