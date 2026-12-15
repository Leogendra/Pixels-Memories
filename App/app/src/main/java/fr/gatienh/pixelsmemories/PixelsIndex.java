package fr.gatienh.pixelsmemories;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Entries of a validated backup indexed by date (yyyy-M-d). The first entry wins if a date appears twice. */
public final class PixelsIndex {

    private final Map<String, Pixels.MoodEntry> entriesByDate = new HashMap<>();
    private int oldestYear = Integer.MAX_VALUE;

    public PixelsIndex(List<Pixels.MoodEntry> moodEntries) {
        for (Pixels.MoodEntry moodEntry : moodEntries) {
            String date = moodEntry.getDate();
            entriesByDate.putIfAbsent(date, moodEntry);
            oldestYear = Math.min(oldestYear, Integer.parseInt(date.substring(0, date.indexOf('-'))));
        }
    }

    public Pixels.MoodEntry find(int year, int month, int day) {
        return entriesByDate.get(year + "-" + month + "-" + day);
    }

    /** Integer.MAX_VALUE if there is no entry, so a loop down to it does not run. */
    public int getOldestYear() {
        return oldestYear;
    }
}
