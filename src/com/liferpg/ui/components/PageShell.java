package com.liferpg.ui.components;

import com.liferpg.util.AppTheme;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Standard page: title bar + scrollable body */
public class PageShell extends JPanel {
    private final JPanel body = new JPanel();

    public PageShell(String title, String subtitle) {
        setLayout(new BorderLayout(0, AppTheme.GAP));
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, AppTheme.PAD, AppTheme.PAD, AppTheme.PAD));

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        header.add(LayoutKit.rowGrow(new SectionHeader(title, subtitle)), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        body.setLayout(new javax.swing.BoxLayout(body, javax.swing.BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 8, 8));

        JScrollPane bodyScroll = AppTheme.scroll(body);
        bodyScroll.getViewport().setBackground(AppTheme.BG);
        add(bodyScroll, BorderLayout.CENTER);
    }

    public void addBlock(Component c) {
        if (c instanceof javax.swing.JComponent jc) {
            body.add(LayoutKit.rowGrow(jc));
        } else {
            body.add(c);
        }
        body.add(LayoutKit.vGap(AppTheme.GAP));
    }

    public JPanel getBody() { return body; }

    public void addHeaderActions(java.awt.Component... actions) {
        java.awt.Component north = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (north instanceof JPanel header) {
            header.add(headerActions(actions), BorderLayout.EAST);
        }
    }

    public static JPanel headerActions(Component... actions) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        for (Component c : actions) p.add(c);
        return p;
    }
}
