package com.liferpg.ui;

import com.liferpg.ui.components.GradientPanel;
import com.liferpg.ui.components.SideNavBar;
import com.liferpg.util.AppTheme;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

public class MainFrame extends JFrame {
    private static final String[] PAGE_KEYS = {"home", "character", "journal", "logs", "settings"};

    private final HomePanel home = new HomePanel();
    private final CharacterPanel character = new CharacterPanel();
    private final JournalPanel journal = new JournalPanel();
    private final CalendarPanel calendar = new CalendarPanel();
    private final SettingsPanel settings;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    public MainFrame() {
        super("Life RPG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 680));
        setSize(1024, 720);
        setLocationRelativeTo(null);

        settings = new SettingsPanel(this::logout);
        home.setOnDataChange(character::refresh);

        GradientPanel root = new GradientPanel();
        root.setLayout(new BorderLayout());

        JPanel west = new JPanel(new BorderLayout());
        west.setOpaque(false);
        west.setPreferredSize(new Dimension(100, 0));
        west.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.BORDER));

        JLabel logo = new JLabel("<html><center><span style='font-size:18px'>⚔</span><br><b>LIFE</b><br>RPG</center></html>");
        logo.setForeground(AppTheme.PRIMARY);
        logo.setFont(AppTheme.FONT_LABEL);
        logo.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 8, 16, 8));
        logo.setHorizontalAlignment(JLabel.CENTER);

        SideNavBar nav = new SideNavBar();
        nav.addItem("⌂", "Home");
        nav.addItem("◆", "Hero");
        nav.addItem("✎", "Journal");
        nav.addItem("▦", "Logs");
        nav.addItem("⚙", "Settings");
        nav.setOnSelect(this::showPage);
        nav.selectTab(0);

        west.add(logo, BorderLayout.NORTH);
        west.add(nav, BorderLayout.CENTER);
        root.add(west, BorderLayout.WEST);

        content.setOpaque(false);
        content.add(home, PAGE_KEYS[0]);
        content.add(character, PAGE_KEYS[1]);
        content.add(journal, PAGE_KEYS[2]);
        content.add(calendar, PAGE_KEYS[3]);
        content.add(settings, PAGE_KEYS[4]);
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);
        showPage(0);
    }

    private void showPage(int index) {
        cards.show(content, PAGE_KEYS[index]);
        switch (index) {
            case 0 -> home.refresh();
            case 1 -> character.refresh();
            case 4 -> settings.refresh();
            default -> {}
        }
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}
