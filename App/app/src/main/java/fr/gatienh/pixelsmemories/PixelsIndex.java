package fr.gatienh.pixelsmemories;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Entries of a validated backup indexed by date (yyyy-M-d). The first entry wins if a date appears twice. */
public final class PixelsIndex {

    private final Map<String, Pixels.MoodEntry> entriesByDate = new HashMap<>();
    private int oldestYear = Integer.MAX_VALUE;
    private Pixels.MoodEntry latestEntry;
    private int latestDateKey = Integer.MIN_VALUE;

    public PixelsIndex(List<Pixels.MoodEntry> moodEntries) {
        for (Pixels.MoodEntry moodEntry : moodEntries) {
            String date = moodEntry.getDate();
            entriesByDate.putIfAbsent(date, moodEntry);
            int[] ymd = parseDate(date);
            oldestYear = Math.min(oldestYear, ymd[0]);
            // Dates are not zero-padded, so they cannot be compared as strings
            int dateKey = ymd[0] * 10000 + ymd[1] * 100 + ymd[2];
            if (dateKey > latestDateKey) {
                latestDateKey = dateKey;
                latestEntry = moodEntry;
            }
        }
    }

    /** Splits a yyyy-M-d date into {year, month, day}. */
    static int[] parseDate(String date) {
        String[] parts = date.split("-");
        return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
    }

    public Pixels.MoodEntry find(int year, int month, int day) {
        return entriesByDate.get(year + "-" + month + "-" + day);
    }

    /** The entry with the most recent date, or null if there is no entry. */
    public Pixels.MoodEntry getLatestEntry() {
        return latestEntry;
    }

    /** Integer.MAX_VALUE if there is no entry, so a loop down to it does not run. */
    public int getOldestYear() {
        return oldestYear;
    }
}
