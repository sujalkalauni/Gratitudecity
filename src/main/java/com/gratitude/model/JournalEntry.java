package com.gratitude.model;

import java.io.Serializable;
import java.time.LocalDate;

public class JournalEntry implements Serializable {

    private final LocalDate date;
    private final String content;
    private boolean missed; // true if user missed this day

    public JournalEntry(LocalDate date, String content) {
        this.date = date;
        this.content = content;
        this.missed = false;
    }

    // Constructor for a missed day
    public JournalEntry(LocalDate date) {
        this.date = date;
        this.content = "";
        this.missed = true;
    }

    public LocalDate getDate() { return date; }
    public String getContent() { return content; }
    public boolean isMissed() { return missed; }
    public void setMissed(boolean missed) { this.missed = missed; }

    @Override
    public String toString() {
        if (missed) return "[MISSED] " + date;
        return "[" + date + "] " + content;
    }
}
