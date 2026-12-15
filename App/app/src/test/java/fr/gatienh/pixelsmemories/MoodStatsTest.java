package fr.gatienh.pixelsmemories;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class MoodStatsTest {

    @Test
    public void singleScore_returnsItself() {
        assertEquals(4.0, MoodStats.calculateAverage(Collections.singletonList(4)), 0.0);
    }

    @Test
    public void severalScores_returnsExactAverage() {
        assertEquals(3.5, MoodStats.calculateAverage(Arrays.asList(3, 4)), 0.0);
    }

    @Test
    public void nonRoundAverage_isNotTruncated() {
        assertEquals(10.0 / 3.0, MoodStats.calculateAverage(Arrays.asList(3, 3, 4)), 1e-9);
    }
}
