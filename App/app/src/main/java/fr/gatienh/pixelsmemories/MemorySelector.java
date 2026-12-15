package fr.gatienh.pixelsmemories;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Orders the memories of the day and keeps the first ones when a limit is set. */
public final class MemorySelector {

    /** Sort order of the memories. The notifications are sent in this order and the limit keeps the first ones. */
    public enum Order {
        OLDEST_FIRST,
        NEWEST_FIRST,
        BEST_SCORE_FIRST;

        /** The order stored at that index, or the default if the index is unknown. */
        public static Order fromIndex(int index) {
            Order[] values = values();
            return (index >= 0 && index < values.length) ? values[index] : OLDEST_FIRST;
        }
    }

    /** A memory of a past year with its rounded mood average. */
    public static final class Candidate {
        private final int year;
        private final double moodValue;
        private final Pixels.MoodEntry entry;

        public Candidate(int year, double moodValue, Pixels.MoodEntry entry) {
            this.year = year;
            this.moodValue = moodValue;
            this.entry = entry;
        }

        public int getYear() {
            return year;
        }

        public double getMoodValue() {
            return moodValue;
        }

        public Pixels.MoodEntry getEntry() {
            return entry;
        }
    }

    private MemorySelector() {
    }

    private static Comparator<Candidate> comparator(Order order) {
        Comparator<Candidate> byOldestYear = Comparator.comparingInt(Candidate::getYear);
        switch (order) {
            case NEWEST_FIRST:
                return byOldestYear.reversed();
            case BEST_SCORE_FIRST:
                // Ties go to the oldest year
                return Comparator.comparingDouble(Candidate::getMoodValue).reversed().thenComparing(byOldestYear);
            case OLDEST_FIRST:
            default:
                return byOldestYear;
        }
    }

    /** Sorted copy of the candidates, cut to the first {@code max} ones. A negative {@code max} means no limit. */
    public static List<Candidate> select(List<Candidate> candidates, Order order, int max) {
        List<Candidate> sorted = new ArrayList<>(candidates);
        sorted.sort(comparator(order));
        if (max >= 0 && sorted.size() > max) {
            return new ArrayList<>(sorted.subList(0, max));
        }
        return sorted;
    }
}
