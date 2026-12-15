package fr.gatienh.pixelsmemories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class MemoryNotifierTest {

    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    private static long millis(int year, int month, int day, int hour, int minute, int second, int milli) {
        Calendar calendar = Calendar.getInstance(PARIS);
        calendar.clear();
        calendar.set(year, month - 1, day, hour, minute, second);
        calendar.set(Calendar.MILLISECOND, milli);
        return calendar.getTimeInMillis();
    }

    @Test
    public void shouldNotify_falseBeforeNotificationTime() {
        long now = millis(2025, 6, 10, 19, 59, 59, 999);
        assertFalse(MemoryNotifier.shouldNotify(now, 20, 0, "2025-06-09", PARIS));
    }

    @Test
    public void shouldNotify_trueAtNotificationTimeWithMillisecondsElapsed() {
        long now = millis(2025, 6, 10, 20, 0, 0, 350);
        assertTrue(MemoryNotifier.shouldNotify(now, 20, 0, "2025-06-09", PARIS));
    }

    @Test
    public void shouldNotify_trueLongAfterNotificationTime() {
        long now = millis(2025, 6, 10, 23, 50, 0, 0);
        assertTrue(MemoryNotifier.shouldNotify(now, 20, 0, "2025-06-09", PARIS));
    }

    @Test
    public void shouldNotify_falseWhenAlreadyNotifiedToday() {
        long now = millis(2025, 6, 10, 21, 0, 0, 0);
        assertFalse(MemoryNotifier.shouldNotify(now, 20, 0, "2025-06-10", PARIS));
    }

    @Test
    public void shouldNotify_trueWhenNeverNotified() {
        long now = millis(2025, 6, 10, 21, 0, 0, 0);
        assertTrue(MemoryNotifier.shouldNotify(now, 20, 0, null, PARIS));
    }

    @Test
    public void shouldNotify_trueTheNextDayAfterNotificationTime() {
        long now = millis(2025, 6, 11, 20, 0, 0, 0);
        assertTrue(MemoryNotifier.shouldNotify(now, 20, 0, "2025-06-10", PARIS));
    }

    @Test
    public void shouldNotify_falseTheNextDayBeforeNotificationTime() {
        long now = millis(2025, 6, 11, 0, 5, 0, 0);
        assertFalse(MemoryNotifier.shouldNotify(now, 20, 0, "2025-06-10", PARIS));
    }

    @Test
    public void formatDate_usesTheGivenTimeZone() {
        long now = millis(2025, 6, 10, 0, 30, 0, 0); // still June 9 in UTC
        assertEquals("2025-06-10", MemoryNotifier.formatDate(now, PARIS));
        assertEquals("2025-06-09", MemoryNotifier.formatDate(now, TimeZone.getTimeZone("UTC")));
    }

    @Test
    public void formatWeekday_isCapitalizedAndLocalized() {
        assertEquals("Tuesday", MemoryNotifier.formatWeekday(2025, 6, 10, Locale.US));
        assertEquals("Mardi", MemoryNotifier.formatWeekday(2025, 6, 10, Locale.FRANCE));
    }

    @Test
    public void formatWeekday_handlesLeapDay() {
        assertEquals("Thursday", MemoryNotifier.formatWeekday(2024, 2, 29, Locale.US));
    }
}
