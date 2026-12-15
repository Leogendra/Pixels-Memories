package fr.gatienh.pixelsmemories;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.Context;
import android.content.Intent;
import android.Manifest;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_NOTIFICATION_PERMISSION = 1;
    private static final String STATE_DATE_MEMORIES = "date_memories";
    Button previousButton, nextButton, settings;
    TextView dateDisplay;
    LinearLayout pixelsContainer;
    Calendar dateMemories;
    PixelsIndex pixelsIndex; // null when there is no valid backup


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                moveTaskToBack(true);
            }
        });

        settings = findViewById(R.id.settings);
        pixelsContainer = findViewById(R.id.pixelsContainer);
        dateDisplay = findViewById(R.id.date_display);

        requestExactAlarmOnce();
        checkNotificationPermission();

        Notification.clearAllNotifications(this);

        dateMemories = Calendar.getInstance();
        if (savedInstanceState != null) {
            dateMemories.setTimeInMillis(savedInstanceState.getLong(STATE_DATE_MEMORIES, dateMemories.getTimeInMillis()));
        }

        previousButton = findViewById(R.id.button_previous);
        previousButton.setOnClickListener(v -> {
            dateMemories.add(Calendar.DAY_OF_MONTH, -1);
            readJsonFromFile(dateMemories);
        });

        nextButton = findViewById(R.id.button_next);
        nextButton.setOnClickListener(v -> {
            dateMemories.add(Calendar.DAY_OF_MONTH, 1);
            readJsonFromFile(dateMemories);
        });

        settings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }


    private void loadPixels() {
        List<Pixels.MoodEntry> moodEntries = new PixelsParser().parsePixelsFile(this, "backup.json");
        pixelsIndex = moodEntries == null ? null : new PixelsIndex(moodEntries);
    }


    private void readJsonFromFile(Calendar today) {

        // Update date display
        SimpleDateFormat sdf = new SimpleDateFormat("d MMMM", Locale.getDefault());
        String formattedDate = capitalizeEachWord(sdf.format(today.getTime()));
        dateDisplay.setText(formattedDate);

        int day = today.get(Calendar.DAY_OF_MONTH);
        int month = today.get(Calendar.MONTH) + 1;
        int year;

        List<String[]> datesList = new ArrayList<>();
        List<String[]> moodsList = new ArrayList<>();
        List<String> avgMoodsList = new ArrayList<>();
        List<String> summariesList = new ArrayList<>();

        if (pixelsIndex != null) {

            // Iterate through the years from the previous one down to the oldest entry
            for (year = today.get(Calendar.YEAR) - 1; year >= pixelsIndex.getOldestYear(); year--) {
                Pixels.MoodEntry moodEntry = pixelsIndex.find(year, month, day);
                if (moodEntry == null) {
                    continue;
                }
                List<Integer> scores = moodEntry.getScores();
                double moodAvg = MoodStats.calculateAverage(scores);

                datesList.add(new String[] {String.valueOf(day), String.valueOf(month), String.valueOf(year)});
                moodsList.add(scores.stream().map(String::valueOf).toArray(String[]::new));
                avgMoodsList.add(String.valueOf(moodAvg));
                summariesList.add(moodEntry.getNotes());
            }

            if (datesList.isEmpty()) {
                summariesList.add(getString(R.string.no_pixel_today));
            }

        }
        else {
            summariesList.add(getString(R.string.no_pixel_file));
        }

        if (datesList.isEmpty()) {
            datesList.add(new String[]{String.valueOf(day), String.valueOf(month), String.valueOf(today.get(Calendar.YEAR))});
            moodsList.add(new String[]{});
            avgMoodsList.add("5");
        }
        createDynamicLayouts(
                datesList.toArray(new String[datesList.size()][]),
                moodsList.toArray(new String[moodsList.size()][]),
                avgMoodsList.toArray(new String[avgMoodsList.size()]),
                summariesList.toArray(new String[summariesList.size()])
        );
    }


    public void createDynamicLayouts(String[][] dates, String[][] moods, String[] moodAvgs, String[] summaries) {
        pixelsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < dates.length; i++) {
            // Create a layout_pixels.xml layout for each date
            View dynamicItem = inflater.inflate(R.layout.layout_pixels, pixelsContainer, false);

            TextView dateTextView = dynamicItem.findViewById(R.id.dateText);
            LinearLayout moodIconsContainer = dynamicItem.findViewById(R.id.moodIconsContainer);
            TextView summaryTextView = dynamicItem.findViewById(R.id.resumeText);

            int day = Integer.parseInt(dates[i][0]);
            int month = Integer.parseInt(dates[i][1]) - 1; // Month is 0-based
            int year = Integer.parseInt(dates[i][2]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);

            SimpleDateFormat sdf = new SimpleDateFormat("EEEE d MMMM yyyy", Locale.getDefault());
            String formattedDate = capitalizeEachWord(sdf.format(calendar.getTime()));

            for (String mood : moods[i]) {
                double moodValue = Double.parseDouble(mood);
                int moodIndex = (int) Math.round(moodValue);
                String iconName = "pixel_" + moodIndex;
                int iconId = this.getResources().getIdentifier(iconName, "drawable", this.getPackageName());

                if (iconId != 0) {
                    ImageView moodIcon = new ImageView(this);
                    moodIcon.setImageResource(iconId);

                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1.0f // Weight of 1 for each icon
                    );
                    moodIcon.setLayoutParams(layoutParams);
                    moodIconsContainer.addView(moodIcon);
                }
            }

            dateTextView.setText(formattedDate);
            summaryTextView.setText(summaries[i]);

            double moodAvg = Double.parseDouble(moodAvgs[i]);
            int moodIndex = (int) Math.round(moodAvg);
            String drawableName = "pixel_entry_border_" + moodIndex;
            int drawableId = this.getResources().getIdentifier(drawableName, "drawable", this.getPackageName());

            // Apply the border drawable to the pixelContainer
            LinearLayout pixelContainer = dynamicItem.findViewById(R.id.pixelContainer);
            pixelContainer.setBackground(ContextCompat.getDrawable(this, drawableId));

            pixelsContainer.addView(dynamicItem);
        }
    }


    public static String capitalizeEachWord(String text) {
        String[] words = text.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1).toLowerCase());
            }
            sb.append(" ");
        }
        return sb.toString().trim();
    }


    private void requestExactAlarmOnce() {
        SharedPreferences sharedPreferences = getSharedPreferences("Parametres", Context.MODE_PRIVATE);
        if (AlarmScheduler.canScheduleExact(this) || sharedPreferences.getBoolean("exact_alarm_asked", false)) {
            return;
        }
        sharedPreferences.edit().putBoolean("exact_alarm_asked", true).apply();
        Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }


    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU // Android 13+
            && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Also runs when coming back from the exact alarm settings screen
        AlarmScheduler.schedule(this);
        // The backup may have been imported in the settings
        loadPixels();
        readJsonFromFile(dateMemories);
    }


    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATE_MEMORIES, dateMemories.getTimeInMillis());
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, getString(R.string.refused_notification), Toast.LENGTH_SHORT).show();
            }
        }
    }

}