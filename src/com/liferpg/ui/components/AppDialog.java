package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Themed dialog — no white Windows chrome, readable text. */
public class AppDialog extends JDialog {
    private final GradientPanel root = new GradientPanel();
    private final JPanel contentHost = new JPanel(new BorderLayout(0, 0));

    public AppDialog(Frame owner, String title, boolean modal) {
        super(owner, modal);
        setUndecorated(true);
        setBackground(AppTheme.BG);
        root.setLayout(new BorderLayout(0, 0));
        root.add(buildTitleBar(title), BorderLayout.NORTH);
        contentHost.setOpaque(false);
        contentHost.setBorder(new EmptyBorder(20, 22, 22, 22));
        root.add(contentHost, BorderLayout.CENTER);
        setContentPane(root);
    }

    public JPanel getContentHost() {
        return contentHost;
    }

    private JPanel buildTitleBar(String title) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(true);
        bar.setBackground(new Color(14, 20, 34));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER));
        bar.setPreferredSize(new Dimension(10, 44));

        JLabel lbl = new JLabel(title);
        lbl.setFont(AppTheme.FONT_SUBHEAD);
        lbl.setForeground(AppTheme.TEXT);
        lbl.setBorder(new EmptyBorder(0, 16, 0, 0));
        bar.add(lbl, BorderLayout.CENTER);

        JLabel close = new JLabel("✕");
        close.setFont(AppTheme.FONT_BODY);
        close.setForeground(AppTheme.TEXT_MUTED);
        close.setBorder(new EmptyBorder(0, 16, 0, 16));
        close.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        close.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });
        bar.add(close, BorderLayout.EAST);
        return bar;
    }

    public void showCentered() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(AppTheme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
        super.paint(g);
    }
}
