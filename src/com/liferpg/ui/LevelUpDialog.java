package com.liferpg.ui;

import com.liferpg.ui.components.AppDialog;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;
import com.liferpg.util.TitleUtil;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;

public class LevelUpDialog extends AppDialog {
    public LevelUpDialog(Frame owner, int level) {
        super(owner, "Level Up", true);
        setMinimumSize(new Dimension(400, 320));

        JPanel host = getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        RoundedPanel card = AppTheme.accentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel burst = new JLabel("LEVEL UP", JLabel.CENTER);
        burst.setFont(AppTheme.FONT_DISPLAY.deriveFont(28f));
        burst.setForeground(AppTheme.PRIMARY);
        burst.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lvl = new JLabel("You reached Level " + level, JLabel.CENTER);
        lvl.setFont(AppTheme.FONT_HEADING);
        lvl.setForeground(AppTheme.TEXT);
        lvl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rank = new JLabel(TitleUtil.getTitle(level), JLabel.CENTER);
        rank.setFont(AppTheme.FONT_SUBHEAD);
        rank.setForeground(TitleUtil.getTitleColor(level));
        rank.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(burst);
        card.add(Box.createVerticalStrut(12));
        card.add(lvl);
        card.add(Box.createVerticalStrut(8));
        card.add(rank);
        host.add(card);
        host.add(Box.createVerticalStrut(20));

        NeonButton ok = NeonButton.primary("CONTINUE");
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.setMaximumSize(new Dimension(200, 48));
        ok.addActionListener(e -> dispose());
        host.add(ok);

        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
    }
}
