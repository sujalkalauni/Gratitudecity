package com.gratitude.ui;

import com.gratitude.model.JournalEntry;
import com.gratitude.service.JournalService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MainWindow extends JFrame {

    private JournalService service;
    private CityPanel cityPanel;
    private JTextArea entryArea;
    private JLabel streakLabel;
    private JLabel statsLabel;
    private JList<String> entryList;
    private DefaultListModel<String> listModel;

    // Colors
    private static final Color BG = new Color(18, 18, 35);
    private static final Color PANEL_BG = new Color(25, 25, 50);
    private static final Color ACCENT = new Color(100, 149, 237);
    private static final Color TEXT = new Color(220, 220, 255);
    private static final Color GREEN = new Color(80, 200, 120);
    private static final Color RED = new Color(220, 80, 80);

    public MainWindow(JournalService service) {
        this.service = service;
        setupWindow();
        buildUI();
        refreshAll();
    }

    private void setupWindow() {
        setTitle("Gratitude City - Daily Journal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setBackground(BG);
        getContentPane().setBackground(BG);
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        // ── TOP: Title + Streak ──────────────────────────────────
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(PANEL_BG);
        topPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("🏙️ Gratitude City");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT);

        streakLabel = new JLabel("🔥 Streak: 0 days");
        streakLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        streakLabel.setForeground(GREEN);

        statsLabel = new JLabel("Written: 0 | Missed: 0");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statsLabel.setForeground(TEXT);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1));
        rightPanel.setBackground(PANEL_BG);
        rightPanel.add(streakLabel);
        rightPanel.add(statsLabel);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ── CENTER: City + Entry ─────────────────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(BG);
        centerPanel.setBorder(new EmptyBorder(0, 10, 0, 10));

        // City skyline
        cityPanel = new CityPanel(service);
        centerPanel.add(cityPanel, BorderLayout.NORTH);

        // Entry area
        JPanel entryPanel = new JPanel(new BorderLayout(0, 8));
        entryPanel.setBackground(PANEL_BG);
        entryPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel entryLabel = new JLabel("Today's Entry");
        entryLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        entryLabel.setForeground(ACCENT);

        entryArea = new JTextArea(5, 30);
        entryArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        entryArea.setBackground(new Color(35, 35, 65));
        entryArea.setForeground(TEXT);
        entryArea.setCaretColor(TEXT);
        entryArea.setLineWrap(true);
        entryArea.setWrapStyleWord(true);
        entryArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane entryScroll = new JScrollPane(entryArea);
        entryScroll.setBorder(BorderFactory.createLineBorder(ACCENT, 1));

        JButton saveBtn = new JButton("Save Today's Entry  +  Add Building");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setBackground(ACCENT);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(new EmptyBorder(12, 20, 12, 20));
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> saveEntry());

        entryPanel.add(entryLabel, BorderLayout.NORTH);
        entryPanel.add(entryScroll, BorderLayout.CENTER);
        entryPanel.add(saveBtn, BorderLayout.SOUTH);

        centerPanel.add(entryPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ── RIGHT: Past Entries ──────────────────────────────────
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(PANEL_BG);
        rightSide.setBorder(new EmptyBorder(10, 10, 10, 10));
        rightSide.setPreferredSize(new Dimension(220, 0));

        JLabel historyLabel = new JLabel("Past Entries");
        historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyLabel.setForeground(ACCENT);
        historyLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        listModel = new DefaultListModel<>();
        entryList = new JList<>(listModel);
        entryList.setBackground(new Color(35, 35, 65));
        entryList.setForeground(TEXT);
        entryList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        entryList.setSelectionBackground(ACCENT);
        entryList.setCellRenderer(new EntryListRenderer());

        // Show full entry on click
        entryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int idx = entryList.getSelectedIndex();
                if (idx >= 0) {
                    List<JournalEntry> entries = service.getEntries();
                    int realIdx = entries.size() - 1 - idx;
                    if (realIdx >= 0) {
                        JournalEntry entry = entries.get(realIdx);
                        if (!entry.isMissed()) {
                            entryArea.setText(entry.getContent());
                            entryArea.setEditable(false);
                        }
                    }
                }
            }
        });

        JScrollPane listScroll = new JScrollPane(entryList);
        listScroll.setBorder(BorderFactory.createLineBorder(ACCENT, 1));

        rightSide.add(historyLabel, BorderLayout.NORTH);
        rightSide.add(listScroll, BorderLayout.CENTER);
        add(rightSide, BorderLayout.EAST);
    }

    private void saveEntry() {
        if (service.hasEntryForToday()) {
            JOptionPane.showMessageDialog(this,
                    "You already wrote today's entry!\nCome back tomorrow.",
                    "Already Done!", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String text = entryArea.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please write something before saving!",
                    "Empty Entry", JOptionPane.WARNING_MESSAGE);
            return;
        }

        service.addEntry(text);
        entryArea.setText("");
        entryArea.setEditable(true);
        refreshAll();

        JOptionPane.showMessageDialog(this,
                "Entry saved! A new building has been added to your city!",
                "Building Added!", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshAll() {
        // Update streak
        int streak = service.getStreak();
        streakLabel.setText("🔥 Streak: " + streak + " day" + (streak != 1 ? "s" : ""));
        streakLabel.setForeground(streak > 0 ? new Color(80, 200, 120) : new Color(220, 80, 80));

        // Update stats
        statsLabel.setText("Written: " + service.getTotalWritten() + "  |  Missed: " + service.getTotalMissed());

        // Update city
        cityPanel.refresh();

        // Update entry list (most recent first)
        listModel.clear();
        List<JournalEntry> entries = service.getEntries();
        for (int i = entries.size() - 1; i >= 0; i--) {
            JournalEntry e = entries.get(i);
            if (e.isMissed()) {
                listModel.addElement("❌ " + e.getDate());
            } else {
                String preview = e.getContent().length() > 25
                        ? e.getContent().substring(0, 25) + "..."
                        : e.getContent();
                listModel.addElement("✅ " + e.getDate() + "\n" + preview);
            }
        }

        // Disable entry if already written today
        if (service.hasEntryForToday()) {
            entryArea.setText("You already wrote today. Come back tomorrow!");
            entryArea.setEditable(false);
        }

        revalidate();
        repaint();
    }

    // Custom list cell renderer for colors
    class EntryListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            String text = value.toString();
            if (text.startsWith("❌")) {
                label.setForeground(new Color(220, 80, 80));
            } else {
                label.setForeground(new Color(80, 200, 120));
            }
            if (!isSelected) label.setBackground(new Color(35, 35, 65));
            label.setBorder(new EmptyBorder(5, 8, 5, 8));
            return label;
        }
    }
}
