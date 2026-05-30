package com.liferpg.ui;

import com.liferpg.service.NameService;
import com.liferpg.service.PlayerService;
import com.liferpg.service.StatsService;
import com.liferpg.ui.components.LayoutKit;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.PageShell;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.ui.components.SectionHeader;
import com.liferpg.ui.components.StatMeter;
import com.liferpg.util.AppTheme;
import com.liferpg.util.TitleUtil;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

public class CharacterPanel extends JPanel {
    private final PageShell shell = new PageShell("Character", "Stats · rank · build");

    public CharacterPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());

        NeonButton goals = NeonButton.ghost("Goals");
        NeonButton craft = NeonButton.ghost("Crafts");
        goals.addActionListener(e -> new GoalsDialog((java.awt.Frame) getTopLevelAncestor()).setVisible(true));
        craft.addActionListener(e -> new CreativityDialog((java.awt.Frame) getTopLevelAncestor(), this::refresh).setVisible(true));

        shell.addHeaderActions(goals, craft);
        add(shell, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        shell.getBody().removeAll();
        try {
            String name = NameService.getName();
            int level = PlayerService.getLevel();
            Map<String, Double> stats = StatsService.loadStats();
            List<String> kids = StatsService.loadCreativityChildren();

            RoundedPanel profile = AppTheme.accentCard();
            profile.setLayout(new BorderLayout(0, 12));

            JPanel center = new JPanel();
            center.setOpaque(false);
            center.setLayout(new javax.swing.BoxLayout(center, javax.swing.BoxLayout.Y_AXIS));
            center.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 8, 8));

            JLabel nameLbl = new JLabel(name.toUpperCase(), JLabel.CENTER);
            nameLbl.setFont(AppTheme.FONT_TITLE.deriveFont(24f));
            nameLbl.setForeground(AppTheme.PRIMARY);
            nameLbl.setAlignmentX(0.5f);

            JLabel rank = new JLabel(TitleUtil.getTitle(level), JLabel.CENTER);
            rank.setFont(AppTheme.FONT_HEADING);
            rank.setForeground(TitleUtil.getTitleColor(level));
            rank.setAlignmentX(0.5f);

            JLabel lvl = new JLabel("Level " + level, JLabel.CENTER);
            lvl.setFont(AppTheme.FONT_BODY);
            lvl.setForeground(AppTheme.TEXT_MUTED);
            lvl.setAlignmentX(0.5f);

            center.add(nameLbl);
            center.add(Box.createVerticalStrut(6));
            center.add(rank);
            center.add(Box.createVerticalStrut(4));
            center.add(lvl);

            RoundedPanel badge = AppTheme.glassCard();
            badge.setLayout(new BorderLayout());
            badge.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
            JLabel mode = new JLabel("MAIN CHARACTER MODE", JLabel.CENTER);
            mode.setFont(AppTheme.FONT_LABEL);
            mode.setForeground(AppTheme.ACCENT_GOLD);
            mode.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
            badge.add(mode, BorderLayout.CENTER);

            profile.add(center, BorderLayout.CENTER);
            profile.add(badge, BorderLayout.SOUTH);
            shell.addBlock(profile);

            shell.addBlock(new SectionHeader("CORE STATS", "Your attribute levels"));

            for (Map.Entry<String, Double> e : stats.entrySet()) {
                if (kids.contains(e.getKey()) || "Creativity".equals(e.getKey())) continue;
                shell.addBlock(new StatMeter(e.getKey(), e.getValue()));
            }

            shell.addBlock(new SectionHeader("CREATIVITY & CRAFTS", "Main skill + custom crafts"));

            shell.addBlock(new StatMeter("Creativity", stats.getOrDefault("Creativity", 1.0)));
            for (String k : kids) {
                shell.addBlock(new StatMeter(k, stats.getOrDefault(k, 1.0)));
            }
            if (kids.isEmpty()) {
                shell.addBlock(UIHelper.muted("Add craft skills with the Crafts button above."));
            }
        } catch (Exception ex) {
            shell.addBlock(UIHelper.muted("Error: " + ex.getMessage()));
        }
        shell.revalidate();
        shell.repaint();
    }
}
