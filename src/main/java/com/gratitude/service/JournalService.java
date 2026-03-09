package com.gratitude.service;

import com.gratitude.model.JournalEntry;
import com.gratitude.util.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JournalService {

    private List<JournalEntry> entries;

    public JournalService() {
        this.entries = FileManager.load();
        fillMissedDays();
    }

    private void fillMissedDays() {
        if (entries.isEmpty()) return;

        LocalDate lastDate = entries.get(entries.size() - 1).getDate();
        LocalDate today = LocalDate.now();

        LocalDate current = lastDate.plusDays(1);
        while (current.isBefore(today)) {
            if (!hasEntryForDate(current)) {
                entries.add(new JournalEntry(current));
            }
            current = current.plusDays(1);
        }
        FileManager.save(entries);
    }

    private boolean hasEntryForDate(LocalDate date) {
        for (JournalEntry e : entries) {
            if (e.getDate().equals(date)) return true;
        }
        return false;
    }

    public boolean hasEntryForToday() {
        LocalDate today = LocalDate.now();
        for (JournalEntry e : entries) {
            if (e.getDate().equals(today) && !e.isMissed()) return true;
        }
        return false;
    }

    public void addEntry(String content) {
        LocalDate today = LocalDate.now();
        entries.removeIf(e -> e.getDate().equals(today) && e.isMissed());
        entries.add(new JournalEntry(today, content));
        FileManager.save(entries);
    }

    public int getStreak() {
        int streak = 0;
        LocalDate check = LocalDate.now();
        while (true) {
            boolean found = false;
            for (JournalEntry e : entries) {
                if (e.getDate().equals(check) && !e.isMissed()) {
                    found = true;
                    break;
                }
            }
            if (found) { streak++; check = check.minusDays(1); }
            else break;
        }
        return streak;
    }

    public int getTotalWritten() {
        int count = 0;
        for (JournalEntry e : entries) if (!e.isMissed()) count++;
        return count;
    }

    public int getTotalMissed() {
        int count = 0;
        for (JournalEntry e : entries) if (e.isMissed()) count++;
        return count;
    }

    public List<JournalEntry> getEntries() { return entries; }

    public List<JournalEntry> getLastN(int n) {
        int size = entries.size();
        return new ArrayList<>(entries.subList(Math.max(0, size - n), size));
    }
}
