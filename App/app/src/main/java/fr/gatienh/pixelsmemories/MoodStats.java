package fr.gatienh.pixelsmemories;

import java.util.List;

public final class MoodStats {

    private MoodStats() {
    }

    public static double calculateAverage(List<Integer> numbers) {
        int sum = 0;
        for (int number : numbers) {
            sum += number;
        }
        return (double) sum / numbers.size();
    }
}
