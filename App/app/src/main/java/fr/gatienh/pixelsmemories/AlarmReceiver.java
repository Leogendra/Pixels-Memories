package fr.gatienh.pixelsmemories;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // Alarms are one-shot: arm the next one first, so no early return or exception below can break the chain
        AlarmScheduler.schedule(context);

        // Get the notification hour and minute from SharedPreferences
        SharedPreferences sharedPreferences = context.getSharedPreferences("Parametres", Context.MODE_PRIVATE);
        int notificationHour = sharedPreferences.getInt("notification_hour", 20);
        int notificationMinute = sharedPreferences.getInt("notification_minute", 0);

        Calendar now = Calendar.getInstance();
        Calendar scheduledTime = Calendar.getInstance();
        scheduledTime.set(Calendar.HOUR_OF_DAY, notificationHour);
        scheduledTime.set(Calendar.MINUTE, notificationMinute);
        scheduledTime.set(Calendar.SECOND, 0);

        // Max allowed time 2 hours after the scheduled time
        Calendar maxAllowedTime = (Calendar) scheduledTime.clone();
        maxAllowedTime.add(Calendar.HOUR_OF_DAY, 2);

        // If the current time is before the scheduled time or after the max allowed time, return
        if (now.before(scheduledTime) || now.after(maxAllowedTime)) {
            return;
        }

        List<Pixels.MoodEntry> moodEntries = new PixelsParser().parsePixelsFile(context, "backup.json");

        // Clear all notifications before sending new ones
        Notification.clearAllNotifications(context);

        if (moodEntries != null) {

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
                    String moodStrings = scores.stream().map(String::valueOf).collect(Collectors.joining(","));
                    memories_number++;
                    Notification.sendNotification(context, pastYear, context.getString(R.string.notification_mood, pastYear, moodStrings), moodEntry.getNotes());
                }
            }
            if (memories_number > 0) {
                Notification.sendSummaryNotification(context, memories_number);
            }
        }
    }
}
