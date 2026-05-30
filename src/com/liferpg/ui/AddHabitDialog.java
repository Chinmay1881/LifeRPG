package com.liferpg.ui;

import com.liferpg.model.Habit;
import com.liferpg.service.HabitsService;
import com.liferpg.service.StatsService;
import com.liferpg.ui.components.AppDialog;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AddHabitDialog extends AppDialog {
    private final JTextField nameField = new JTextField();
    private final JCheckBox positive = new JCheckBox("Positive quest (good habit)");
    private final Map<String, JComboBox<Integer>> effectBoxes = new LinkedHashMap<>();
    private final Runnable onSaved;

    public AddHabitDialog(Frame owner, Runnable onSaved) {
        super(owner, "New Habit", true);
        this.onSaved = onSaved;
        setSize(520, 580);
        setMinimumSize(new Dimension(480, 500));

        JPanel host = getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        RoundedPanel form = AppTheme.glassCard();
        form.setLayout(new BorderLayout(0, 12));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));

        AppTheme.styleField(nameField);
        nameField.setPreferredSize(new Dimension(400, 44));
        AppTheme.styleCheckBox(positive);
        positive.setSelected(true);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(UIHelper.heading("HABIT NAME"));
        top.add(Box.createVerticalStrut(6));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        top.add(nameField);
        top.add(Box.createVerticalStrut(10));
        top.add(positive);
        form.add(top, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(0, 2, 12, 10));
        statsPanel.setOpaque(true);
        statsPanel.setBackground(AppTheme.BG_ELEVATED);
        statsPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        loadStats(statsPanel);
        form.add(UIHelper.scroll(statsPanel), BorderLayout.CENTER);

        host.add(form);
        host.add(Box.createVerticalStrut(16));

        NeonButton save = NeonButton.primary("Save habit");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.setMaximumSize(new Dimension(180, 48));
        save.addActionListener(e -> saveHabit());
        host.add(save);

        pack();
        setLocationRelativeTo(owner);
    }

    private void loadStats(JPanel statsPanel) {
        new Thread(() -> {
            try {
                List<String> stats = new ArrayList<>(StatsService.BASE_STATS);
                stats.addAll(StatsService.loadCreativityChildren());
                javax.swing.SwingUtilities.invokeLater(() -> {
                    statsPanel.add(UIHelper.heading("STAT"));
                    statsPanel.add(UIHelper.heading("IMPACT"));
                    for (String s : stats) {
                        JLabel lbl = new JLabel(s);
                        lbl.setForeground(AppTheme.TEXT);
                        lbl.setFont(AppTheme.FONT_BODY);
                        JComboBox<Integer> box = new JComboBox<>(new Integer[]{0, 1, 2, 3});
                        AppTheme.styleComboBox(box);
                        box.setPreferredSize(new Dimension(120, 36));
                        box.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
                            String t = value == null || value == 0 ? "Off"
                                    : value == 1 ? "Low" : value == 2 ? "Med" : "High";
                            JLabel l = new JLabel(t);
                            l.setOpaque(true);
                            l.setBackground(isSelected ? AppTheme.SURFACE_HOVER : AppTheme.INPUT_BG);
                            l.setForeground(isSelected ? AppTheme.PRIMARY : AppTheme.TEXT);
                            l.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
                            return l;
                        });
                        effectBoxes.put(s, box);
                        statsPanel.add(lbl);
                        statsPanel.add(box);
                    }
                });
            } catch (Exception ex) {
                UIHelper.toast(this, ex.getMessage());
            }
        }).start();
    }

    private void saveHabit() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            UIHelper.toast(this, "Enter a habit name");
            return;
        }
        Map<String, Integer> effects = new LinkedHashMap<>();
        for (Map.Entry<String, JComboBox<Integer>> e : effectBoxes.entrySet()) {
            int v = (Integer) e.getValue().getSelectedItem();
            if (v > 0) effects.put(e.getKey(), v);
        }
        new Thread(() -> {
            try {
                List<Habit> list = HabitsService.load();
                list.add(new Habit(name, positive.isSelected(), effects));
                HabitsService.save(list);
                javax.swing.SwingUtilities.invokeLater(() -> {
                    if (onSaved != null) onSaved.run();
                    dispose();
                });
            } catch (Exception ex) {
                UIHelper.toast(this, ex.getMessage());
            }
        }).start();
    }
}
