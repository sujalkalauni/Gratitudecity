package com.gratitude.util;

import com.gratitude.model.JournalEntry;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String FILE = "journal.ser";

    public static void save(List<JournalEntry> entries) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(entries);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<JournalEntry> load() {
        File file = new File(FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<JournalEntry>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
