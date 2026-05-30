package com.liferpg.ui;

import com.liferpg.model.Habit;
import com.liferpg.service.AuthService;
import com.liferpg.service.HabitsService;
import com.liferpg.service.NameService;
import com.liferpg.service.ResetService;
import com.liferpg.ui.components.HabitCard;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.PageShell;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.List;

public class SettingsPanel extends JPanel {
    private final PageShell shell = new PageShell("Settings", "Profile · habits · danger zone");
    private Runnable onLogout;

    public SettingsPanel(Runnable onLogout) {
        this.onLogout = onLogout;
        setOpaque(false);
        setLayout(new BorderLayout());

        NeonButton addHabit = NeonButton.primary("+ New habit");
        addHabit.addActionListener(e ->
                new AddHabitDialog((java.awt.Frame) getTopLevelAncestor(), this::refresh).setVisible(true));
        shell.addHeaderActions(addHabit);

        add(shell, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        shell.getBody().removeAll();
        try {
            String name = NameService.getName();

            RoundedPanel profile = AppTheme.glassCard();
            profile.setLayout(new BorderLayout(12, 0));
            JLabel nm = new JLabel(name);
            nm.setFont(AppTheme.FONT_HEADING);
            nm.setForeground(AppTheme.TEXT);
            NeonButton edit = NeonButton.ghost("Edit name");
            edit.addActionListener(e -> changeName(name));
            profile.add(nm, BorderLayout.CENTER);
            profile.add(edit, BorderLayout.EAST);
            shell.addBlock(profile);

            shell.addBlock(UIHelper.section("YOUR HABITS", null));
            List<Habit> habits = HabitsService.load();
            for (int i = 0; i < habits.size(); i++) {
                Habit h = habits.get(i);
                int idx = i;
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setOpaque(false);
                com.liferpg.ui.components.LayoutKit.stretch(row, 84);
                HabitCard card = new HabitCard(h);
                card.setOnClick(() -> {});
                NeonButton del = NeonButton.danger("Delete");
                del.setPreferredSize(new java.awt.Dimension(90, 40));
                del.addActionListener(e -> deleteHabit(idx));
                row.add(card, BorderLayout.CENTER);
                row.add(del, BorderLayout.EAST);
                shell.addBlock(row);
            }

            shell.addBlock(javax.swing.Box.createVerticalStrut(8));
            RoundedPanel danger = AppTheme.glassCard();
            danger.setLayout(new javax.swing.BoxLayout(danger, javax.swing.BoxLayout.Y_AXIS));
            JLabel warn = new JLabel("Factory reset wipes all progress");
            warn.setForeground(AppTheme.TEXT_MUTED);
            warn.setFont(AppTheme.FONT_SMALL);
            NeonButton reset = NeonButton.danger("Reset everything");
            reset.addActionListener(e -> confirmReset());
            NeonButton logout = NeonButton.ghost("Log out");
            logout.addActionListener(e -> {
                AuthService.logout();
                if (onLogout != null) onLogout.run();
            });
            danger.add(warn);
            danger.add(javax.swing.Box.createVerticalStrut(8));
            danger.add(reset);
            danger.add(javax.swing.Box.createVerticalStrut(6));
            danger.add(logout);
            shell.addBlock(danger);

        } catch (Exception ex) {
            shell.addBlock(UIHelper.muted(ex.getMessage()));
        }
        shell.revalidate();
        shell.repaint();
    }

    private void changeName(String current) {
        String input = UIHelper.prompt(this, "Player name", "Enter your display name:", current);
        if (input != null && !input.isBlank()) {
            new Thread(() -> {
                try {
                    NameService.setName(input.trim());
                    javax.swing.SwingUtilities.invokeLater(this::refresh);
                } catch (Exception ex) {
                    UIHelper.toast(this, ex.getMessage());
                }
            }).start();
        }
    }

    private void deleteHabit(int index) {
        if (!UIHelper.confirm(this, "Delete habit", "Delete this habit permanently?")) return;
        new Thread(() -> {
            try {
                List<Habit> habits = HabitsService.load();
                habits.remove(index);
                HabitsService.save(habits);
                javax.swing.SwingUtilities.invokeLater(this::refresh);
            } catch (Exception ex) {
                UIHelper.toast(this, ex.getMessage());
            }
        }).start();
    }

    private void confirmReset() {
        String typed = UIHelper.prompt(this, "Factory reset",
                "Type RESET to wipe XP, stats, habits, journal, and goals.", "");
        if (typed != null && "RESET".equals(typed.trim())) {
            new Thread(() -> {
                try {
                    ResetService.resetEverything();
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        UIHelper.toast(this, "All data wiped.");
                        refresh();
                    });
                } catch (Exception ex) {
                    UIHelper.toast(this, ex.getMessage());
                }
            }).start();
        }
    }
}
