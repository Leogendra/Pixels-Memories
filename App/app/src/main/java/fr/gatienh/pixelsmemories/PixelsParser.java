package fr.gatienh.pixelsmemories;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PixelsParser {

    /** Returns null if the file is missing or invalid, so the app treats it as having no data. */
    public List<Pixels.MoodEntry> parsePixelsFile(Context context, String fileName) {
        File file = new File(context.getFilesDir(), fileName);

        try (Reader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            List<Pixels.MoodEntry> moodEntries = parse(reader);
            return isValid(moodEntries) ? moodEntries : null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    /** Returns null if the content is not a JSON list of entries. */
    public List<Pixels.MoodEntry> parse(Reader reader) {
        Type moodEntryListType = new TypeToken<List<Pixels.MoodEntry>>() {}.getType();

        try {
            return new Gson().fromJson(reader, moodEntryListType);
        } catch (JsonParseException e) {
            e.printStackTrace();
            return null;
        }
    }


    /** A list is valid if it is not empty and every entry has a date (yyyy-M-d) and at least one score. */
    public boolean isValid(List<Pixels.MoodEntry> moodEntries) {
        if (moodEntries == null || moodEntries.isEmpty()) {
            return false;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-M-d", Locale.US);
        dateFormat.setLenient(false);

        for (Pixels.MoodEntry moodEntry : moodEntries) {
            if (moodEntry == null || moodEntry.getDate() == null) {
                return false;
            }
            List<Double> scores = moodEntry.getRawScores();
            if (scores == null || scores.isEmpty() || scores.contains(null)) {
                return false;
            }
            String date = moodEntry.getDate();
            ParsePosition position = new ParsePosition(0);
            if (dateFormat.parse(date, position) == null || position.getIndex() != date.length()) {
                return false;
            }
        }
        return true;
    }
}
