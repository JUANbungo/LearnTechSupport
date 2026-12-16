package com.learntech.progress;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The learning progress database: per-scenario attempts, best scores and
 * modes, persisted as JSON next to the application.
 */
public class ProgressTracker {

    public static class ScenarioProgress {
        public int attempts = 0;
        public int bestScore = -1;
        public String lastMode = "";
    }

    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public Map<String, ScenarioProgress> entries = new HashMap<>();

    public ProgressTracker(Path file) {
        this.file = file;
        load();
    }

    public void record(String scenarioId, int score, String mode) {
        ScenarioProgress p = entries.computeIfAbsent(scenarioId, k -> new ScenarioProgress());
        p.attempts++;
        p.bestScore = Math.max(p.bestScore, score);
        p.lastMode = mode;
        save();
    }

    public String render() {
        List<String> lines = new ArrayList<>();
        lines.add("=================================================================");
        lines.add(" LEARNING PROGRESS  (stored in " + file.getFileName() + ")");
        lines.add("=================================================================");
        if (entries.isEmpty()) {
            lines.add(" No completed sessions yet. Start a lab!");
            lines.add("=================================================================");
            return String.join(System.lineSeparator(), lines);
        }
        for (Map.Entry<String, ScenarioProgress> e : entries.entrySet()) {
            String best = e.getValue().bestScore < 0 ? "n/a" : String.valueOf(e.getValue().bestScore);
            lines.add(" " + e.getKey() + "  attempts: " + e.getValue().attempts
                + "  best score: " + best + "  last mode: " + e.getValue().lastMode);
        }
        lines.add("=================================================================");
        return String.join(System.lineSeparator(), lines);
    }

    private void load() {
        try {
            if (Files.exists(file)) {
                entries = gson.fromJson(Files.readString(file), new TypeToken<Map<String, ScenarioProgress>>() { }.getType());
            }
        } catch (Exception e) {
            entries = new HashMap<>();
        }
        if (entries == null) {
            entries = new HashMap<>();
        }
    }

    private void save() {
        try {
            Files.writeString(file, gson.toJson(entries));
        } catch (IOException e) {
            // Progress is a nice-to-have; never crash the lab over it.
        }
    }
}
