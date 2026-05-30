package com.liferpg.ui;

import com.liferpg.ui.components.AppDialog;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.ui.components.SectionHeader;
import com.liferpg.util.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;

public final class UIHelper {
    private UIHelper() {}

    public static RoundedPanel card() {
        return AppTheme.glassCard();
    }

    public static RoundedPanel accentCard() {
        return AppTheme.accentCard();
    }

    public static SectionHeader section(String tag, String title) {
        return new SectionHeader(tag, title);
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_LABEL);
        l.setForeground(AppTheme.PRIMARY);
        l.setOpaque(false);
        l.setBorder(new EmptyBorder(4, 4, 8, 4));
        return l;
    }

    public static JLabel muted(String text) {
        return messageLabel(text, AppTheme.TEXT_MUTED);
    }

    public static JLabel bodyText(String text) {
        return messageLabel(text, AppTheme.TEXT);
    }

    /** Multiline label with guaranteed readable size. */
    public static JLabel messageLabel(String text, java.awt.Color color) {
        String hex = String.format("#%06X", color.getRGB() & 0xFFFFFF);
        JLabel l = new JLabel("<html><body style='width:340px;color:" + hex
                + ";font-size:14px;line-height:1.5'>" + escapeHtml(text) + "</body></html>");
        l.setOpaque(false);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension pref = l.getPreferredSize();
        int h = Math.max(pref.height + 8, 36);
        l.setPreferredSize(new Dimension(360, h));
        l.setMinimumSize(new Dimension(200, h));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        l.setBorder(new EmptyBorder(4, 4, 8, 4));
        return l;
    }

    public static JTextArea journalArea() {
        JTextArea area = AppTheme.createTextArea(6);
        area.setMinimumSize(new Dimension(200, 120));
        area.setPreferredSize(new Dimension(400, 140));
        return area;
    }

    public static JScrollPane scroll(JComponent view) {
        return AppTheme.scroll(view);
    }

    public static String prompt(Component parent, String title, String message, String defaultValue) {
        Frame owner = parent != null ? (Frame) SwingUtilities.getWindowAncestor(parent) : null;
        AppDialog d = new AppDialog(owner, title, true);
        JPanel host = d.getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        RoundedPanel card = AppTheme.accentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        card.add(messageLabel(message, AppTheme.TEXT));
        card.add(Box.createVerticalStrut(14));

        JTextField field = new JTextField(defaultValue != null ? defaultValue : "");
        AppTheme.styleField(field);
        field.setPreferredSize(new Dimension(360, 44));
        field.setMinimumSize(new Dimension(200, 44));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(field);

        host.add(card);
        host.add(Box.createVerticalStrut(16));

        final String[] result = {null};
        JPanel actions = actionRow();
        NeonButton ok = NeonButton.primary("OK");
        NeonButton cancel = NeonButton.ghost("Cancel");
        ok.addActionListener(e -> { result[0] = field.getText(); d.dispose(); });
        cancel.addActionListener(e -> d.dispose());
        actions.add(cancel);
        actions.add(ok);
        host.add(actions);

        d.pack();
        d.setMinimumSize(new Dimension(420, 240));
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        SwingUtilities.invokeLater(field::requestFocusInWindow);
        return result[0];
    }

    public static boolean confirm(Component parent, String title, String message) {
        Frame owner = parent != null ? (Frame) SwingUtilities.getWindowAncestor(parent) : null;
        AppDialog d = new AppDialog(owner, title, true);
        JPanel host = d.getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        RoundedPanel card = AppTheme.accentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(messageLabel(message, AppTheme.TEXT));
        host.add(card);
        host.add(Box.createVerticalStrut(18));

        final boolean[] result = {false};
        JPanel actions = actionRow();
        NeonButton no = NeonButton.ghost("No");
        NeonButton yes = NeonButton.primary("Yes");
        no.addActionListener(e -> d.dispose());
        yes.addActionListener(e -> { result[0] = true; d.dispose(); });
        actions.add(no);
        actions.add(yes);
        host.add(actions);

        d.pack();
        d.setMinimumSize(new Dimension(400, 200));
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        return result[0];
    }

    /** Non-blocking notification — auto-closes, does not steal typing focus from parent. */
    public static void toast(Component parent, String message) {
        Frame owner = parent != null ? (Frame) SwingUtilities.getWindowAncestor(parent) : null;
        AppDialog d = new AppDialog(owner, "Life RPG", false);

        JPanel host = d.getContentHost();
        host.setLayout(new BoxLayout(host, BoxLayout.Y_AXIS));

        RoundedPanel card = AppTheme.accentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(messageLabel(message, AppTheme.TEXT));
        card.add(Box.createVerticalStrut(12));
        NeonButton ok = NeonButton.primary("OK");
        ok.setAlignmentX(Component.LEFT_ALIGNMENT);
        ok.addActionListener(e -> d.dispose());
        card.add(ok);
        host.add(card);

        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);

        Timer t = new Timer(2800, e -> d.dispose());
        t.setRepeats(false);
        t.start();
    }

    private static JPanel actionRow() {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return p;
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
