package fr.gatienh.pixelsmemories;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class PixelsIndexTest {

    private static Pixels.MoodEntry entry(String date, String notes) {
        Pixels.MoodEntry moodEntry = new Pixels.MoodEntry();
        moodEntry.setDate(date);
        moodEntry.setNotes(notes);
        return moodEntry;
    }

    @Test
    public void find_returnsEntryOfTheDate() {
        Pixels.MoodEntry target = entry("2021-3-7", "target");
        PixelsIndex index = new PixelsIndex(Arrays.asList(entry("2020-3-7", "other"), target));
        assertSame(target, index.find(2021, 3, 7));
    }

    @Test
    public void find_returnsNullWhenNoEntry() {
        PixelsIndex index = new PixelsIndex(Collections.singletonList(entry("2021-3-7", "a")));
        assertNull(index.find(2021, 3, 8));
    }

    @Test
    public void find_keepsFirstEntryOfDuplicatedDate() {
        Pixels.MoodEntry first = entry("2021-3-7", "first");
        PixelsIndex index = new PixelsIndex(Arrays.asList(first, entry("2021-3-7", "second")));
        assertSame(first, index.find(2021, 3, 7));
    }

    @Test
    public void oldestYear_isTheSmallestYearOfTheEntries() {
        PixelsIndex index = new PixelsIndex(Arrays.asList(entry("2021-3-7", "a"), entry("2018-12-31", "b"), entry("2024-1-1", "c")));
        assertEquals(2018, index.getOldestYear());
    }

    @Test
    public void oldestYear_withoutEntries_stopsAnyLoop() {
        assertEquals(Integer.MAX_VALUE, new PixelsIndex(Collections.<Pixels.MoodEntry>emptyList()).getOldestYear());
    }

    @Test
    public void getLatestEntry_comparesDatesNumericallyNotAsStrings() {
        Pixels.MoodEntry latest = entry("2024-10-2", "latest");
        PixelsIndex index = new PixelsIndex(Arrays.asList(entry("2024-9-30", "a"), latest, entry("2023-12-31", "b")));
        assertSame(latest, index.getLatestEntry());
    }

    @Test
    public void getLatestEntry_returnsNullWhenNoEntry() {
        assertNull(new PixelsIndex(Collections.emptyList()).getLatestEntry());
    }

    @Test
    public void parseDate_splitsNonPaddedDate() {
        assertArrayEquals(new int[]{2024, 9, 3}, PixelsIndex.parseDate("2024-9-3"));
    }
}
