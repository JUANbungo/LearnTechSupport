package com.learntech;

import com.learntech.progress.ProgressTracker;
import com.learntech.ui.ConsoleUI;

import java.nio.file.Path;

/**
 * LearnTechSupport - Interactive IT Troubleshooting Academy.
 * Entry point of the application.
 */
public class Main {

    public static void main(String[] args) {
        ProgressTracker progress = new ProgressTracker(Path.of(args.length > 0 ? args[0] : "progress.json"));
        ConsoleUI ui = new ConsoleUI(progress);
        ui.run();
    }
}
