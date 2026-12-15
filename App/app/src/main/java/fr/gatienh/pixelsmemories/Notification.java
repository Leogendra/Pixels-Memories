package fr.gatienh.pixelsmemories;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class Notification {

    public static final String CHANNEL_ID = "pixels_memories";
    /** Free ID: 0 is the summary and the memory years are used for the memories. */
    private static final int TEST_NOTIFICATION_ID = 1;
    public static final String NOTIFICATION_GROUP_KEY = "fr.gatienh.pixelsmemories.MEMORIES_GROUP";


    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, context.getString(R.string.app_name), NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }
    }


    /** Opens MainActivity when the notification is tapped. */
    private static PendingIntent createContentIntent(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }


    /** The small icon is a monochrome mask tinted with the app color. */
    private static NotificationCompat.Builder newBuilder(Context context) {
        return new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.dark_blue));
    }


    /**
     * The memory year is the notification ID: unique per day since there is one memory per year, and 0 stays free for the summary.
     * The rank (0 = first to show) is the position in the order chosen by the user.
     */
    public static void sendNotification(Context context, int memoryYear, int rank, String title, String message) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        PendingIntent pendingIntent = createContentIntent(context);

        NotificationCompat.Builder builder = newBuilder(context)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setGroup(NOTIFICATION_GROUP_KEY) // Define the group of the notification
                .setSortKey(String.format(Locale.US, "%02d", rank)) // Android shows the group in sort key order, not in sending order
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

        notificationManager.notify(memoryYear, builder.build());
    }


    /** Same look as a memory notification, but ungrouped and with its own ID so it never replaces a real one. */
    public static void sendTestNotification(Context context, String title, String message) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationCompat.Builder builder = newBuilder(context)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(createContentIntent(context))
                .setAutoCancel(true)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

        notificationManager.notify(TEST_NOTIFICATION_ID, builder.build());
    }


    public static void sendSummaryNotification(Context context, int numberOfNotifications) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        PendingIntent pendingIntent = createContentIntent(context);

        NotificationCompat.Builder builder = newBuilder(context)
                .setContentTitle(context.getString(R.string.app_name))
                .setContentText(context.getResources().getQuantityString(R.plurals.memories_count, numberOfNotifications, numberOfNotifications))
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setGroup(NOTIFICATION_GROUP_KEY)
                .setGroupSummary(true); // This is the summary notification

        notificationManager.notify(0, builder.build()); // ID fixed to 0 for the summary notification
    }


    public static void clearAllNotifications(Context context) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancelAll();
    }



}