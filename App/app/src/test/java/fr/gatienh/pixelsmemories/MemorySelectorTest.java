package fr.gatienh.pixelsmemories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MemorySelectorTest {

    private static MemorySelector.Candidate candidate(int year, double moodValue) {
        return new MemorySelector.Candidate(year, moodValue, null);
    }

    private static List<MemorySelector.Candidate> sample() {
        // Deliberately unsorted
        return Arrays.asList(candidate(2021, 3.0), candidate(2019, 5.0), candidate(2023, 2.0), candidate(2020, 5.0));
    }

    private static List<Integer> years(List<MemorySelector.Candidate> candidates) {
        List<Integer> years = new ArrayList<>();
        for (MemorySelector.Candidate candidate : candidates) {
            years.add(candidate.getYear());
        }
        return years;
    }

    @Test
    public void select_oldestFirstSortsByYearAscending() {
        List<MemorySelector.Candidate> result = MemorySelector.select(sample(), MemorySelector.Order.OLDEST_FIRST, -1);
        assertEquals(Arrays.asList(2019, 2020, 2021, 2023), years(result));
    }

    @Test
    public void select_newestFirstSortsByYearDescending() {
        List<MemorySelector.Candidate> result = MemorySelector.select(sample(), MemorySelector.Order.NEWEST_FIRST, -1);
        assertEquals(Arrays.asList(2023, 2021, 2020, 2019), years(result));
    }

    @Test
    public void select_bestScoreFirstBreaksTiesWithOldestYear() {
        List<MemorySelector.Candidate> result = MemorySelector.select(sample(), MemorySelector.Order.BEST_SCORE_FIRST, -1);
        assertEquals(Arrays.asList(2019, 2020, 2021, 2023), years(result));
    }

    @Test
    public void select_bestScoreFirstPutsHighestFirst() {
        List<MemorySelector.Candidate> candidates = Arrays.asList(candidate(2019, 2.0), candidate(2020, 4.5), candidate(2021, 3.0));
        List<MemorySelector.Candidate> result = MemorySelector.select(candidates, MemorySelector.Order.BEST_SCORE_FIRST, -1);
        assertEquals(Arrays.asList(2020, 2021, 2019), years(result));
    }

    @Test
    public void select_limitKeepsTheFirstOnesOfTheOrder() {
        assertEquals(Arrays.asList(2019, 2020), years(MemorySelector.select(sample(), MemorySelector.Order.OLDEST_FIRST, 2)));
        assertEquals(Arrays.asList(2023, 2021), years(MemorySelector.select(sample(), MemorySelector.Order.NEWEST_FIRST, 2)));
        assertEquals(Arrays.asList(2019, 2020), years(MemorySelector.select(sample(), MemorySelector.Order.BEST_SCORE_FIRST, 2)));
    }

    @Test
    public void select_limitLargerThanSizeKeepsEverything() {
        assertEquals(4, MemorySelector.select(sample(), MemorySelector.Order.OLDEST_FIRST, 10).size());
    }

    @Test
    public void select_zeroLimitKeepsNothing() {
        assertTrue(MemorySelector.select(sample(), MemorySelector.Order.OLDEST_FIRST, 0).isEmpty());
    }

    @Test
    public void select_doesNotModifyTheInput() {
        List<MemorySelector.Candidate> input = sample();
        MemorySelector.select(input, MemorySelector.Order.NEWEST_FIRST, 1);
        assertEquals(Arrays.asList(2021, 2019, 2023, 2020), years(input));
    }

    @Test
    public void orderFromIndex_mapsKnownIndexesAndFallsBackToOldestFirst() {
        assertEquals(MemorySelector.Order.OLDEST_FIRST, MemorySelector.Order.fromIndex(0));
        assertEquals(MemorySelector.Order.NEWEST_FIRST, MemorySelector.Order.fromIndex(1));
        assertEquals(MemorySelector.Order.BEST_SCORE_FIRST, MemorySelector.Order.fromIndex(2));
        assertEquals(MemorySelector.Order.OLDEST_FIRST, MemorySelector.Order.fromIndex(42));
        assertEquals(MemorySelector.Order.OLDEST_FIRST, MemorySelector.Order.fromIndex(-1));
    }
}
