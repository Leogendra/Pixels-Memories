package fr.gatienh.pixelsmemories;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

public class AlarmSchedulerTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    private static long millis(TimeZone zone, int year, int month, int day, int hour, int minute, int second, int ms) {
        Calendar calendar = Calendar.getInstance(zone);
        calendar.clear();
        calendar.set(year, month - 1, day, hour, minute, second);
        calendar.set(Calendar.MILLISECOND, ms);
        return calendar.getTimeInMillis();
    }

    @Test
    public void beforeTarget_schedulesToday() {
        long now = millis(UTC, 2026, 12, 15, 9, 30, 12, 345);
        assertEquals(millis(UTC, 2026, 12, 15, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, UTC));
    }

    @Test
    public void afterTarget_schedulesTomorrow() {
        long now = millis(UTC, 2026, 12, 15, 21, 0, 0, 0);
        assertEquals(millis(UTC, 2026, 12, 16, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, UTC));
    }

    @Test
    public void exactlyAtTarget_schedulesTomorrow() {
        long now = millis(UTC, 2026, 12, 15, 20, 0, 0, 0);
        assertEquals(millis(UTC, 2026, 12, 16, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, UTC));
    }

    @Test
    public void firedAlarmMillisecondsLater_schedulesTomorrow() {
        long now = millis(UTC, 2026, 12, 15, 20, 0, 0, 457);
        assertEquals(millis(UTC, 2026, 12, 16, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, UTC));
    }

    @Test
    public void justBeforeTarget_schedulesToday() {
        long now = millis(UTC, 2026, 12, 15, 19, 59, 59, 999);
        assertEquals(millis(UTC, 2026, 12, 15, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, UTC));
    }

    @Test
    public void monthEnd_rollsOver() {
        long now = millis(UTC, 2026, 12, 31, 20, 0, 0, 100);
        assertEquals(millis(UTC, 2027, 1, 1, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, UTC));
    }

    @Test
    public void daylightSavingChange_keepsWallClockTime() {
        // Europe/Paris switches to summer time on 2027-03-28
        long now = millis(PARIS, 2027, 3, 27, 20, 0, 0, 100);
        assertEquals(millis(PARIS, 2027, 3, 28, 20, 0, 0, 0), AlarmScheduler.nextTriggerMillis(now, 20, 0, PARIS));
    }
}
