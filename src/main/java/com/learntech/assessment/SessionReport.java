package com.learntech.assessment;

import java.util.ArrayList;
import java.util.List;

/**
 * The end-of-lab report: identification accuracy, commands, decisions, root
 * cause, whether the solution worked, mistakes, time and ticket quality.
 */
public class SessionReport {

    public String scenarioId = "";
    public String scenarioTitle = "";
    public String mode = "";
    public int overallScore;
    public int rootCauseScore;      // out of 40
    public int resolutionScore;     // out of 25
    public int ticketScore;         // out of 20
    public int efficiencyScore;     // out of 15
    public boolean rootCauseIdentified;
    public boolean solutionWorked;
    public List<String> commandsUsed = new ArrayList<>();
    public List<String> mistakes = new ArrayList<>();
    public int hintsUsed;
    public long elapsedSeconds;
    public String ticketText = "";
    public String aiFeedback = "";
    public List<String> recommendedLessons = new ArrayList<>();

    public String gradeLetter() {
        if (overallScore >= 90) return "A";
        if (overallScore >= 80) return "B";
        if (overallScore >= 70) return "C";
        if (overallScore >= 60) return "D";
        return "F";
    }

    public String render() {
        List<String> lines = new ArrayList<>();
        lines.add("=================================================================");
        lines.add(" SESSION REPORT - " + scenarioId + " (" + mode + " mode)");
        lines.add("=================================================================");
        lines.add(String.format(" Overall score:       %d/100  (%s)", overallScore, gradeLetter()));
        lines.add(String.format(" Root cause accuracy: %d/40  (%s)", rootCauseScore, rootCauseIdentified ? "identified" : "missed"));
        lines.add(" Problem resolved:    " + (solutionWorked ? "yes (25/25)" : "NO (0/25)"));
        lines.add(String.format(" Ticket quality:      %d/20", ticketScore));
        lines.add(String.format(" Efficiency:          %d/15  (%d hints, %d commands)", efficiencyScore, hintsUsed, commandsUsed.size()));
        lines.add(String.format(" Time taken:          %dm %02ds", elapsedSeconds / 60, elapsedSeconds % 60));
        lines.add("-----------------------------------------------------------------");
        lines.add(" Commands used:");
        if (commandsUsed.isEmpty()) {
            lines.add("   (none)");
        }
        for (String c : commandsUsed) {
            lines.add("   - " + c);
        }
        lines.add("-----------------------------------------------------------------");
        lines.add(" Mistakes and coaching points:");
        if (mistakes.isEmpty()) {
            lines.add("   None recorded. Good discipline.");
        }
        for (String m : mistakes) {
            lines.add("   - " + m);
        }
        lines.add("-----------------------------------------------------------------");
        lines.add(" Ticket as submitted:");
        for (String t : ticketText.split(System.lineSeparator())) {
            lines.add("   " + t);
        }
        lines.add("-----------------------------------------------------------------");
        lines.add(" Recommended lessons:");
        for (String l : recommendedLessons) {
            lines.add("   - " + l);
        }
        if (aiFeedback != null && !aiFeedback.isBlank()) {
            lines.add("-----------------------------------------------------------------");
            lines.add(" AI senior engineer feedback:");
            for (String a : aiFeedback.split(System.lineSeparator())) {
                lines.add("   " + a);
            }
        }
        lines.add("=================================================================");
        return String.join(System.lineSeparator(), lines);
    }
}
