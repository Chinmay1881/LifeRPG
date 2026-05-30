package com.liferpg.ui;

import com.liferpg.service.JournalService;
import com.liferpg.ui.components.NeonButton;
import com.liferpg.ui.components.PageShell;
import com.liferpg.ui.components.RoundedPanel;
import com.liferpg.util.AppTheme;

import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.Timer;
import java.util.TimerTask;

public class JournalPanel extends JPanel {
    private final JTextArea area = AppTheme.createTextArea(16);
    private Timer saveTimer;

    public JournalPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        PageShell shell = new PageShell("Journal", "Reflect on today");

        NeonButton save = NeonButton.primary("Save entry");
        save.addActionListener(e -> save(true));
        shell.addHeaderActions(save);

        RoundedPanel editor = AppTheme.glassCard();
        editor.setLayout(new BorderLayout());
        var scroll = UIHelper.scroll(area);
        scroll.setPreferredSize(new Dimension(400, 320));
        editor.add(scroll, BorderLayout.CENTER);

        shell.addBlock(editor);
        shell.addBlock(UIHelper.muted("Auto-saves while you type"));

        area.setText("What did you accomplish today?\nWhat did you learn?\nHow do you feel?");
        area.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { scheduleSave(); }
            public void removeUpdate(DocumentEvent e) { scheduleSave(); }
            public void changedUpdate(DocumentEvent e) { scheduleSave(); }
        });

        add(shell, BorderLayout.CENTER);
        loadJournal();
    }

    private void scheduleSave() {
        if (saveTimer != null) saveTimer.cancel();
        saveTimer = new Timer(true);
        saveTimer.schedule(new TimerTask() {
            @Override public void run() { save(false); }
        }, 900);
    }

    private void loadJournal() {
        new Thread(() -> {
            try {
                String text = JournalService.loadForDate(JournalService.todayKey());
                if (text != null && !text.isEmpty()) {
                    SwingUtilities.invokeLater(() -> area.setText(text));
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private void save(boolean toast) {
        new Thread(() -> {
            try {
                JournalService.save(area.getText());
                if (toast) SwingUtilities.invokeLater(() -> UIHelper.toast(this, "Journal saved"));
            } catch (Exception ex) {
                if (toast) SwingUtilities.invokeLater(() -> UIHelper.toast(this, ex.getMessage()));
            }
        }).start();
    }
}
