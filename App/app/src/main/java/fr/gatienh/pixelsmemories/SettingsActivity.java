package fr.gatienh.pixelsmemories;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.TimePicker;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String[]> pickJsonFile = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            fileUri -> {
                if (fileUri != null) {
                    updatePixelFile(fileUri);
                }
            });
    private Button saveButton;
    private TextView minPixelValueTextView, maxMemoriesTextView;
    private TimePicker timeNotification;
    private SeekBar minPixelValueSlider, maxMemoriesSlider;
    private Spinner memoriesOrderSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        timeNotification = findViewById(R.id.timeNotification);
        minPixelValueTextView = findViewById(R.id.minPixelValueTextView);
        maxMemoriesTextView = findViewById(R.id.maxMemoriesTextView);
        minPixelValueSlider = findViewById(R.id.minPixelValueSlider);
        maxMemoriesSlider = findViewById(R.id.maxMemoriesSlider);
        memoriesOrderSpinner = findViewById(R.id.memoriesOrderSpinner);
        memoriesOrderSpinner.setAdapter(ArrayAdapter.createFromResource(this, R.array.memories_order_options, android.R.layout.simple_spinner_dropdown_item));

        loadSettings();

        minPixelValueSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateMinPixelsSlider(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        maxMemoriesSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateNumberPixelsSlider(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        saveButton = findViewById(R.id.buttonSave);
        saveButton.setOnClickListener(v -> {
            saveSettings();
            // The new time may already be past today: notify now instead of waiting for tomorrow
            MemoryNotifier.notifyIfDue(this);
            finish(); // MainActivity is below in the back stack and reloads in onResume
        });
    }


    public void sendTestNotification(View view) {
        if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            Toast.makeText(this, R.string.notifications_disabled, Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(intent);
            return;
        }
        if (!MemoryNotifier.sendTestNotification(this)) {
            Toast.makeText(this, R.string.no_pixel_file, Toast.LENGTH_LONG).show();
        }
    }


    public String getPixelsLastEntryDate() {

        PixelsParser jsonParser = new PixelsParser();
        List<Pixels.MoodEntry> moodEntries = jsonParser.parsePixelsFile(this,"backup.json");

        if (moodEntries != null) {

            Date mostRecentDate = null;
            @SuppressLint("SimpleDateFormat") SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            try {
                mostRecentDate = dateFormat.parse("1900-01-01");
            } catch (ParseException e) {
                e.printStackTrace();
            }

            for (Pixels.MoodEntry moodEntry : moodEntries) {
                try {
                    Date currentDate = dateFormat.parse(moodEntry.getDate());
                    if (currentDate.after(mostRecentDate)) {
                        mostRecentDate = currentDate;
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String formattedDate = sdf.format(mostRecentDate);
            return getResources().getQuantityString(R.plurals.last_entry_summary, moodEntries.size(), formattedDate, moodEntries.size());
        }
        else {
            return getString(R.string.never);
        }
    }


    private void updatePixelFile(Uri fileUri) {

        String jsonContent = readJsonFile(fileUri);
        if (jsonContent == null) {
            Toast.makeText(this, R.string.import_error, Toast.LENGTH_LONG).show();
            return;
        }

        PixelsParser jsonParser = new PixelsParser();
        List<Pixels.MoodEntry> moodEntries = jsonParser.parse(new StringReader(jsonContent));
        if (!jsonParser.isValid(moodEntries)) {
            Toast.makeText(this, R.string.import_invalid, Toast.LENGTH_LONG).show();
            return;
        }

        // Write to a temporary file first so a failed write never destroys the previous backup
        File outputFile = new File(getFilesDir(), "backup.json");
        File tempFile = new File(getFilesDir(), "backup.json.tmp");
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(tempFile), StandardCharsets.UTF_8)) {
            writer.write(jsonContent);
        }
        catch (IOException e) {
            e.printStackTrace();
            tempFile.delete();
            Toast.makeText(this, R.string.import_error, Toast.LENGTH_LONG).show();
            return;
        }

        if (!tempFile.renameTo(outputFile)) {
            tempFile.delete();
            Toast.makeText(this, R.string.import_error, Toast.LENGTH_LONG).show();
            return;
        }

        readTextFromFile();
    }


    public void selectJsonFile(View view) {
        pickJsonFile.launch(new String[]{"application/json"});
    }

    private String readJsonFile(Uri fileUri) {
        if (fileUri == null) {
            return null;
        }

        try (InputStream inputStream = getContentResolver().openInputStream(fileUri)) {
            if (inputStream == null) {
                return null;
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = inputStream.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
            return buffer.toString(StandardCharsets.UTF_8.name());
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void readTextFromFile() {
        String mostRecentDate = getPixelsLastEntryDate();

        TextView fileNameTextView = findViewById(R.id.importButtonTextView);
        fileNameTextView.setText(getString(R.string.last_backup) + mostRecentDate);
    }


    private void updateMinPixelsSlider(int progress) {
        float sliderValue = 1 + (progress / 10f);
        minPixelValueTextView.setText(getString(R.string.minimal_value) + sliderValue);
    }

    private void updateNumberPixelsSlider(int progress) {
        if (progress < 10) {
            maxMemoriesTextView.setText(getString(R.string.maximal_number) + progress);
        }
        else {
            maxMemoriesTextView.setText(getString(R.string.maximal_number) + "∞");
        }
    }


    private void saveSettings() {
        int hour = timeNotification.getHour();
        int minute = timeNotification.getMinute();

        int sliderMinValue = minPixelValueSlider.getProgress();
        int sliderMaxValue = maxMemoriesSlider.getProgress();

        // Save the new parameter values in SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("Parametres", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("notification_hour", hour);
        editor.putInt("notification_minute", minute);
        editor.putInt("min_pixels_value", sliderMinValue);
        editor.putInt("max_memories_value", sliderMaxValue);
        editor.putInt("memories_order", memoriesOrderSpinner.getSelectedItemPosition());
        editor.apply();
    }


    private void loadSettings() {
        readTextFromFile();

        SharedPreferences sharedPreferences = getSharedPreferences("Parametres", Context.MODE_PRIVATE);
        int notificationHour = sharedPreferences.getInt("notification_hour", 20);
        int notificationMinute = sharedPreferences.getInt("notification_minute", 0);
        int sliderMinValue = sharedPreferences.getInt("min_pixels_value", 0);
        int sliderNumberValue = sharedPreferences.getInt("max_memories_value", 10);

        minPixelValueSlider.setProgress(sliderMinValue);
        updateMinPixelsSlider(sliderMinValue);

        maxMemoriesSlider.setProgress(sliderNumberValue);
        updateNumberPixelsSlider(sliderNumberValue);

        memoriesOrderSpinner.setSelection(sharedPreferences.getInt("memories_order", 0));

        timeNotification.setHour(notificationHour);
        timeNotification.setMinute(notificationMinute);
    }

}