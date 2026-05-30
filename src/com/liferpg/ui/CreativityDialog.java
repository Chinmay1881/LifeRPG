package com.liferpg.ui;

import com.liferpg.service.StatsService;
import com.liferpg.ui.components.AppDialog;
import com.liferpg.ui.components.LayoutKit;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.List;

public class CreativityDialog extends AppDialog {
    private final JPanel list = new JPanel();
    private final Runnable onUpdate;

    public CreativityDialog(Frame owner, Runnable onUpdate) {
        super(owner, "Creative Skills", true);
        this.onUpdate = onUpdate;
        setSize(500, 520);
        setMinimumSize(new Dimension(460, 400));

        JPanel host = getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        JLabel sub = UIHelper.muted("Track skills like guitar, coding, art, etc.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        host.add(sub);
        host.add(Box.createVerticalStrut(12));

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(true);
        list.setBackground(AppTheme.BG_ELEVATED);
        var scroll = UIHelper.scroll(list);
        scroll.setPreferredSize(new Dimension(440, 300));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        host.add(scroll);
        host.add(Box.createVerticalStrut(16));

        NeonButton add = NeonButton.primary("+ Add skill");
        add.setAlignmentX(Component.LEFT_ALIGNMENT);
        add.setMaximumSize(new Dimension(200, 48));
        add.addActionListener(e -> {
            String name = UIHelper.prompt(this, "Add skill", "Name your creative skill:", "");
            if (name != null && !name.isBlank()) {
                new Thread(() -> {
                    try {
                        StatsService.addCreativityChild(name.trim());
                        reload();
                        if (onUpdate != null) onUpdate.run();
                    } catch (Exception ex) {
                        UIHelper.toast(this, ex.getMessage());
                    }
                }).start();
            }
        });
        host.add(add);

        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
        reload();
    }

    private void reload() {
        new Thread(() -> {
            try {
                List<String> kids = StatsService.loadCreativityChildren();
                javax.swing.SwingUtilities.invokeLater(() -> {
                    list.removeAll();
                    if (kids.isEmpty()) {
                        list.add(LayoutKit.rowGrow(UIHelper.muted("No skills yet — add one below.")));
                    }
                    for (String k : kids) {
                        RoundedPanel row = AppTheme.glassCard();
                        row.setLayout(new BorderLayout());
                        JLabel lbl = new JLabel(k);
                        lbl.setForeground(AppTheme.TEXT);
                        lbl.setFont(AppTheme.FONT_BODY.deriveFont(java.awt.Font.BOLD));
                        lbl.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
                        row.add(lbl, BorderLayout.CENTER);
                        LayoutKit.stretch(row, 48);
                        list.add(LayoutKit.rowGrow(row));
                        list.add(LayoutKit.vGap(8));
                    }
                    list.revalidate();
                    list.repaint();
                });
            } catch (Exception ex) {
                UIHelper.toast(this, ex.getMessage());
            }
        }).start();
    }
}
