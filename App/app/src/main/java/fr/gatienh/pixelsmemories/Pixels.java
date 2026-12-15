package fr.gatienh.pixelsmemories;

import java.util.ArrayList;
import java.util.List;

public class Pixels {
    public static class MoodEntry {
        private String date;
        private String type;
        private List<Double> scores;
        private String notes;
        private List<Tag> tags;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        /** Scores as read from the file, possibly decimal or out of range. */
        public List<Double> getRawScores() {
            return scores;
        }

        /** Scores truncated to an integer and clamped to 1..5. Only call on validated entries. */
        public List<Integer> getScores() {
            List<Integer> clamped = new ArrayList<>();
            for (Double score : scores) {
                clamped.add(Math.max(1, Math.min(5, score.intValue())));
            }
            return clamped;
        }

        public void setScores(List<Double> scores) {
            this.scores = scores;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public List<Tag> getTags() {
            return tags;
        }

        public void setTags(List<Tag> tags) {
            this.tags = tags;
        }
    }

    public static class Tag {
        private String type;

        private List<String> entries;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<String> getEntries() {
            return entries;
        }

        public void setEntries(List<String> entries) {
            this.entries = entries;
        }
    }
}
