package fr.gatienh.pixelsmemories;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.stream.Collectors;

public final class MemoryNotifier {

    private static final String KEY_LAST_NOTIFIED_DATE = "last_notified_date";

    private MemoryNotifier() {
    }

    static String formatDate(long millis, TimeZone timeZone) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        format.setTimeZone(timeZone);
        return format.format(millis);
    }

    /** Capitalized weekday name of a calendar date (month is 1-based), e.g. "Monday" or "Lundi". */
    static String formatWeekday(int year, int month, int day, Locale locale) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month - 1, day);
        String weekday = new SimpleDateFormat("EEEE", locale).format(calendar.getTime());
        return weekday.substring(0, 1).toUpperCase(locale) + weekday.substring(1);
    }

    static String memoryTitle(Context context, int year, int month, int day, List<Integer> scores) {
        String moodStrings = scores.stream().map(String::valueOf).collect(Collectors.joining(","));
        return context.getString(R.string.notification_mood, formatWeekday(year, month, day, Locale.getDefault()), year, moodStrings);
    }

    /**
     * True once the notification time of the day has passed and nothing was sent yet today.
     * There is no upper bound: a late trigger (reboot, settings change) still notifies until midnight.
     */
    static boolean shouldNotify(long nowMillis, int hour, int minute, String lastNotifiedDate, TimeZone timeZone) {
        Calendar scheduled = Calendar.getInstance(timeZone);
        scheduled.setTimeInMillis(nowMillis);
        scheduled.set(Calendar.HOUR_OF_DAY, hour);
        scheduled.set(Calendar.MINUTE, minute);
        scheduled.set(Calendar.SECOND, 0);
        scheduled.set(Calendar.MILLISECOND, 0);

        if (nowMillis < scheduled.getTimeInMillis()) {
            return false;
        }
        return !formatDate(nowMillis, timeZone).equals(lastNotifiedDate);
    }

    /** Sends the memories of the day if the rule above allows it. */
    public static void notifyIfDue(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("Parametres", Context.MODE_PRIVATE);
        int notificationHour = sharedPreferences.getInt("notification_hour", 20);
        int notificationMinute = sharedPreferences.getInt("notification_minute", 0);

        long nowMillis = System.currentTimeMillis();
        TimeZone timeZone = TimeZone.getDefault();
        String lastNotifiedDate = sharedPreferences.getString(KEY_LAST_NOTIFIED_DATE, null);
        if (!shouldNotify(nowMillis, notificationHour, notificationMinute, lastNotifiedDate, timeZone)) {
            return;
        }

        // Written before sending, even when there is nothing to send: one evaluation per day
        sharedPreferences.edit().putString(KEY_LAST_NOTIFIED_DATE, formatDate(nowMillis, timeZone)).commit();

        List<Pixels.MoodEntry> moodEntries = new PixelsParser().parsePixelsFile(context, "backup.json");

        // Clear all notifications before sending new ones
        Notification.clearAllNotifications(context);

        if (moodEntries == null) {
            return;
        }

        int memories_number = 0;

        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH) + 1;

        int sliderMinPixelValue = sharedPreferences.getInt("min_pixels_value", 0);
        int sliderMaxMemories = sharedPreferences.getInt("max_memories_value", 0);
        float minPixelsValue = 1 + (sliderMinPixelValue / 10f);

        PixelsIndex pixelsIndex = new PixelsIndex(moodEntries);

        // Iterate through the years from the previous one down to the oldest entry
        for (int pastYear = calendar.get(Calendar.YEAR) - 1; pastYear >= pixelsIndex.getOldestYear(); pastYear--) {
            if ((sliderMaxMemories != 10) && (memories_number >= sliderMaxMemories)) {break;}
            Pixels.MoodEntry moodEntry = pixelsIndex.find(pastYear, month, day);
            if (moodEntry == null) {
                continue;
            }

            List<Integer> scores = moodEntry.getScores();
            double moodAvg = MoodStats.calculateAverage(scores);
            double moodValue = Math.round(moodAvg * 10.0) / 10.0;

            if (moodValue >= minPixelsValue) {
                memories_number++;
                Notification.sendNotification(context, pastYear, memoryTitle(context, pastYear, month, day, scores), moodEntry.getNotes());
            }
        }
        if (memories_number > 0) {
            Notification.sendSummaryNotification(context, memories_number);
        }
    }

    /** Notifies the most recent entry as if it were a memory, ignoring every filter and the once-a-day rule. Returns false if there is no entry. */
    public static boolean sendTestNotification(Context context) {
        List<Pixels.MoodEntry> moodEntries = new PixelsParser().parsePixelsFile(context, "backup.json");
        if (moodEntries == null) {
            return false;
        }
        Pixels.MoodEntry latestEntry = new PixelsIndex(moodEntries).getLatestEntry();
        if (latestEntry == null) {
            return false;
        }
        int[] ymd = PixelsIndex.parseDate(latestEntry.getDate());
        Notification.sendTestNotification(context, memoryTitle(context, ymd[0], ymd[1], ymd[2], latestEntry.getScores()), latestEntry.getNotes());
        return true;
    }
}
