package com.liferpg.ui;

import com.liferpg.service.GoalService;
import com.liferpg.ui.components.AppDialog;
import com.liferpg.ui.components.LayoutKit;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.ui.components.SectionHeader;
import com.liferpg.util.AppTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;

public class GoalsDialog extends AppDialog {
    private final JTextArea mainGoal = AppTheme.createTextArea(5);
    private final JPanel subList = new JPanel();
    private final JLabel saveStatus = new JLabel(" ");
    private List<String> subGoals = new ArrayList<>();

    public GoalsDialog(Frame owner) {
        super(owner, "Goals", true);
        setMinimumSize(new Dimension(560, 640));
        setSize(580, 680);
        setLocationRelativeTo(owner);

        JPanel host = getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("YOUR GOALS");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        host.add(title);

        host.add(new SectionHeader("MAIN QUEST", "Ultimate life goal"));
        host.add(Box.createVerticalStrut(8));

        RoundedPanel mainCard = AppTheme.glassCard();
        mainCard.setLayout(new BorderLayout());
        mainCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        mainGoal.setLineWrap(true);
        mainGoal.setWrapStyleWord(true);
        JScrollPane mainScroll = UIHelper.scroll(mainGoal);
        mainScroll.setPreferredSize(new Dimension(500, 140));
        mainScroll.setMinimumSize(new Dimension(300, 120));
        mainCard.add(mainScroll, BorderLayout.CENTER);
        host.add(mainCard);
        host.add(Box.createVerticalStrut(20));

        host.add(new SectionHeader("SIDE QUESTS", "Smaller milestones"));
        host.add(Box.createVerticalStrut(8));

        subList.setLayout(new BoxLayout(subList, BoxLayout.Y_AXIS));
        subList.setOpaque(true);
        subList.setBackground(AppTheme.BG_ELEVATED);
        subList.setAlignmentX(Component.LEFT_ALIGNMENT);

        JScrollPane subScroll = UIHelper.scroll(subList);
        subScroll.setPreferredSize(new Dimension(500, 200));
        subScroll.setMinimumSize(new Dimension(300, 160));
        subScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        subScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        host.add(subScroll);
        host.add(Box.createVerticalStrut(12));

        saveStatus.setFont(AppTheme.FONT_SMALL);
        saveStatus.setForeground(AppTheme.PRIMARY);
        saveStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        host.add(saveStatus);

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        NeonButton add = NeonButton.ghost("+ Side quest");
        NeonButton save = NeonButton.primary("Save goals");
        add.addActionListener(e -> addSubGoal());
        save.addActionListener(e -> saveAll());
        actions.add(add);
        actions.add(save);
        host.add(actions);

        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
        load();
        SwingUtilities.invokeLater(mainGoal::requestFocusInWindow);
    }

    private void load() {
        new Thread(() -> {
            try {
                String main = GoalService.getMainGoal();
                List<String> subs = GoalService.getSubGoals();
                SwingUtilities.invokeLater(() -> {
                    mainGoal.setText(main != null ? main : "");
                    mainGoal.setCaretPosition(0);
                    subGoals = new ArrayList<>(subs);
                    rebuildSubList();
                });
            } catch (Exception ex) {
                saveStatus.setForeground(AppTheme.DANGER);
                saveStatus.setText("Error: " + ex.getMessage());
            }
        }).start();
    }

    private void rebuildSubList() {
        subList.removeAll();
        if (subGoals.isEmpty()) {
            subList.add(LayoutKit.rowGrow(UIHelper.muted("No side quests yet — tap + Side quest to add one.")));
        }
        for (int i = 0; i < subGoals.size(); i++) {
            int idx = i;
            RoundedPanel row = AppTheme.glassCard();
            row.setLayout(new BorderLayout(12, 0));

            JLabel t = new JLabel(subGoals.get(i));
            t.setForeground(AppTheme.TEXT);
            t.setFont(AppTheme.FONT_BODY.deriveFont(java.awt.Font.BOLD));

            NeonButton del = NeonButton.danger("Remove");
            del.setPreferredSize(new Dimension(92, 40));
            del.addActionListener(e -> {
                subGoals.remove(idx);
                saveAll();
                rebuildSubList();
            });
            row.add(t, BorderLayout.CENTER);
            row.add(del, BorderLayout.EAST);
            LayoutKit.stretch(row, 60);
            subList.add(LayoutKit.rowGrow(row));
            subList.add(LayoutKit.vGap(8));
        }
        subList.revalidate();
        subList.repaint();
    }

    private void addSubGoal() {
        String input = UIHelper.prompt(this, "Side quest", "What do you want to achieve?", "");
        if (input != null && !input.isBlank()) {
            subGoals.add(input.trim());
            saveAll();
            rebuildSubList();
        }
    }

    private void saveAll() {
        new Thread(() -> {
            try {
                GoalService.setMainGoal(mainGoal.getText().trim());
                GoalService.saveSubGoals(subGoals);
                SwingUtilities.invokeLater(() -> {
                    saveStatus.setForeground(AppTheme.PRIMARY);
                    saveStatus.setText("Saved successfully.");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    saveStatus.setForeground(AppTheme.DANGER);
                    saveStatus.setText("Save failed: " + ex.getMessage());
                });
            }
        }).start();
    }
}
