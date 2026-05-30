package com.liferpg.util;

import com.liferpg.ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Container;
import java.awt.Font;
import java.awt.Insets;

public final class AppTheme {
    public static final Color BG_DEEP = hex(0x060A12);
    public static final Color BG = hex(0x0B0F1A);
    public static final Color BG_ELEVATED = hex(0x12182A);
    public static final Color SURFACE = hex(0x161D32);
    public static final Color SURFACE_HOVER = hex(0x1C2540);
    public static final Color INPUT_BG = hex(0x1A2238);

    public static final Color PRIMARY = hex(0x19FFA9);
    public static final Color PRIMARY_DIM = hex(0x0D9966);
    public static final Color SECONDARY = hex(0x9B5BFF);
    public static final Color ACCENT_GOLD = hex(0xFFD54F);

    public static final Color BORDER = new Color(25, 255, 169, 45);
    public static final Color BORDER_STRONG = new Color(25, 255, 169, 90);
    public static final Color GLOW = new Color(25, 255, 169, 35);

    public static final Color TEXT = hex(0xF4F7FF);
    public static final Color TEXT_MUTED = hex(0x8B95B0);
    public static final Color TEXT_DIM = hex(0x5C6478);

    public static final Color DANGER = hex(0xFF4D6D);
    public static final Color DANGER_DIM = hex(0x992D41);
    public static final Color WARNING = hex(0xFFB020);

    public static final int RADIUS = 16;
    public static final int PAD = 20;
    public static final int GAP = 14;

    public static final Font FONT_DISPLAY = new Font("Segoe UI", Font.BOLD, 36);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 11);

    private AppTheme() {}

    public static Color hex(int rgb) {
        return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
    }

    public static void installGlobal() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("control", SURFACE);
        UIManager.put("info", SURFACE);
        UIManager.put("nimbusBase", BG);
        UIManager.put("nimbusAlertYellow", WARNING);
        UIManager.put("nimbusDisabledText", TEXT_DIM);

        put("Panel.background", BG);
        put("Panel.foreground", TEXT);
        put("Label.background", BG);
        put("Label.foreground", TEXT);

        put("TextField.background", INPUT_BG);
        put("TextField.foreground", TEXT);
        put("TextField.caretForeground", PRIMARY);
        put("TextField.selectionBackground", PRIMARY_DIM);
        put("TextField.selectionForeground", Color.BLACK);

        put("TextArea.background", INPUT_BG);
        put("TextArea.foreground", TEXT);
        put("TextArea.caretForeground", PRIMARY);
        put("TextArea.selectionBackground", PRIMARY_DIM);
        put("TextArea.selectionForeground", Color.BLACK);

        put("ComboBox.background", INPUT_BG);
        put("ComboBox.foreground", TEXT);
        put("ComboBox.selectionBackground", SURFACE_HOVER);
        put("ComboBox.selectionForeground", PRIMARY);

        put("CheckBox.background", BG);
        put("CheckBox.foreground", TEXT);
        put("RadioButton.background", BG);
        put("RadioButton.foreground", TEXT);

        put("ScrollPane.background", BG);
        put("Viewport.background", BG_ELEVATED);
        put("ScrollBar.background", BG_ELEVATED);
        put("ScrollBar.track", BG_ELEVATED);
        put("ScrollBar.thumb", SURFACE_HOVER);
        put("ScrollBar.thumbHighlight", PRIMARY_DIM);
        put("ScrollBar.thumbDarkShadow", SURFACE);
        put("ScrollBar.thumbShadow", SURFACE);

        put("OptionPane.background", SURFACE);
        put("OptionPane.foreground", TEXT);
        put("OptionPane.messageForeground", TEXT);
        put("OptionPane.buttonFont", FONT_BODY);
        put("OptionPane.messageFont", FONT_BODY);

        put("Button.background", SURFACE);
        put("Button.foreground", TEXT);
    }

    private static void put(String key, Object value) {
        UIManager.put(key, value);
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);

        Color vp = BG_ELEVATED;
        if (view instanceof JTextArea ta) {
            vp = INPUT_BG;
            styleTextArea(ta);
            ta.setMinimumSize(new Dimension(200, 100));
        } else if (view instanceof JTextField) {
            vp = INPUT_BG;
        } else if (view instanceof JPanel p) {
            vp = p.isOpaque() ? p.getBackground() : BG_ELEVATED;
        }

        sp.getViewport().setBackground(vp);
        sp.getViewport().setOpaque(true);
        sp.setBackground(BG);
        sp.getVerticalScrollBar().setUI(new com.liferpg.ui.components.FlatScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new com.liferpg.ui.components.FlatScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.getHorizontalScrollBar().setUnitIncrement(20);
        sp.setWheelScrollingEnabled(true);
        return sp;
    }

    public static void styleTextArea(JTextArea area) {
        area.setOpaque(true);
        area.setBackground(INPUT_BG);
        area.setForeground(TEXT);
        area.setCaretColor(PRIMARY);
        area.setSelectedTextColor(Color.BLACK);
        area.setSelectionColor(PRIMARY_DIM);
        area.setFont(FONT_BODY);
        area.setBorder(new EmptyBorder(14, 14, 14, 14));
    }

    public static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 32);
        styleTextArea(area);
        area.setRows(rows);
        int lineH = area.getFontMetrics(area.getFont()).getHeight();
        int h = Math.max(rows * lineH + 28, 100);
        area.setPreferredSize(new Dimension(400, h));
        area.setMinimumSize(new Dimension(200, h));
        return area;
    }

    public static void styleLabel(JLabel label) {
        label.setForeground(TEXT);
        label.setOpaque(false);
    }

    public static void styleComboBox(JComboBox<?> box) {
        box.setBackground(INPUT_BG);
        box.setForeground(TEXT);
        box.setFont(FONT_BODY);
        box.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    }

    public static void styleCheckBox(JCheckBox box) {
        box.setBackground(BG);
        box.setForeground(TEXT);
        box.setOpaque(false);
        box.setFont(FONT_BODY);
    }

    public static void styleRadio(JRadioButton radio) {
        radio.setBackground(BG);
        radio.setForeground(TEXT);
        radio.setOpaque(false);
        radio.setFont(FONT_BODY);
    }

    /** Apply dark colors to JOptionPane and plain Swing children. */
    public static void applyDarkTree(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JLabel lbl) {
                lbl.setForeground(TEXT);
                lbl.setBackground(BG);
            } else if (c instanceof JTextArea ta) {
                styleTextArea(ta);
            } else if (c instanceof JTextField tf) {
                styleField(tf);
            } else if (c instanceof JComboBox<?> cb) {
                styleComboBox(cb);
            } else if (c instanceof JCheckBox chk) {
                styleCheckBox(chk);
            } else if (c instanceof JRadioButton rb) {
                styleRadio(rb);
            } else if (c instanceof JScrollPane sp) {
                sp.getViewport().setBackground(BG_ELEVATED);
                sp.getViewport().setOpaque(true);
            } else if (c instanceof JPanel p && p.isOpaque()) {
                p.setBackground(SURFACE);
            }
            if (c instanceof Container cont) {
                applyDarkTree(cont);
            }
        }
    }

    public static RoundedPanel glassCard() {
        RoundedPanel p = new RoundedPanel(SURFACE, RADIUS);
        p.setBorderColor(BORDER);
        p.setBorderWidth(1);
        p.setPadding(new Insets(12, 14, 12, 14));
        return p;
    }

    public static RoundedPanel accentCard() {
        RoundedPanel p = new RoundedPanel(new Color(22, 35, 55), RADIUS);
        p.setBorderColor(BORDER_STRONG);
        p.setGlowColor(GLOW);
        p.setPadding(new Insets(16, 18, 16, 18));
        return p;
    }

    public static void styleField(JTextField field) {
        field.setOpaque(true);
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT);
        field.setCaretColor(PRIMARY);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14)));
    }

    public static final Color CARD = SURFACE;
    public static final Color CARD_LIGHT = BG_ELEVATED;
    public static final Font TITLE_FONT = FONT_DISPLAY;
    public static final Font HEADING = FONT_HEADING;
    public static final Font BODY = FONT_BODY;
}
