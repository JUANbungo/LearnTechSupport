package com.learntech.assessment;

import com.learntech.engine.SimulationEngine;
import com.learntech.scenarios.Scenario;

import java.util.List;

/**
 * The assessment engine. It scores accuracy, resolution, ticket documentation
 * quality and efficiency, and detects common mistakes. The simulation engine,
 * not the AI, decides whether the fix actually worked.
 */
public class AssessmentEngine {

    public SessionReport grade(Scenario scenario, SimulationEngine engine, Ticket ticket,
                               List<String> commandLog, int hintsUsed, long elapsedSeconds) {
        SessionReport report = new SessionReport();
        report.scenarioId = scenario.id();
        report.scenarioTitle = scenario.title();
        report.mode = "SESSION";

        // Root cause identification accuracy (40 points)
        String rc = ticket.rootCause == null ? "" : ticket.rootCause.toLowerCase();
        int matches = 0;
        for (String kw : scenario.rootCauseKeywords()) {
            if (rc.contains(kw.toLowerCase())) {
                matches++;
            }
        }
        report.rootCauseIdentified = matches > 0;
        report.rootCauseScore = matches > 0 ? 40 : (rc.length() > 10 ? 8 : 0);

        // Did the simulated system actually get fixed? (25 points)
        report.solutionWorked = scenario.isResolved(engine.state);
        report.resolutionScore = report.solutionWorked ? 25 : 0;

        // Ticket documentation quality (20 points)
        String all = (ticket.title + " " + ticket.rootCause + " " + ticket.steps + " " + ticket.resolution).toLowerCase();
        int q = 0;
        if (all.length() >= 150) q += 4;
        if (all.length() >= 350) q += 2;
        if (all.contains("root cause") || all.contains("caused by") || all.contains("because")) q += 5;
        if (all.contains("resolution") || all.contains("fix") || all.contains("applied")
            || all.contains("restart") || all.contains("renew")) q += 5;
        if (all.contains("verified") || all.contains("tested") || all.contains("confirmed")
            || all.contains("ping") || all.contains("nslookup")) q += 4;
        report.ticketScore = Math.min(q, 20);

        // Efficiency (15 points): hints and excessive commands cost points
        int commands = commandLog.size();
        int eff = 15 - 2 * Math.max(0, hintsUsed) - Math.max(0, commands - 12) / 2;
        report.efficiencyScore = Math.max(0, Math.min(15, eff));

        report.overallScore = report.rootCauseScore + report.resolutionScore + report.ticketScore + report.efficiencyScore;
        report.commandsUsed.addAll(commandLog);
        report.hintsUsed = hintsUsed;
        report.elapsedSeconds = elapsedSeconds;
        report.ticketText = ticket.render();

        // Mistake detection
        if (!report.rootCauseIdentified) {
            report.mistakes.add("The root cause in the ticket does not match the actual cause of the fault.");
        }
        if (!report.solutionWorked) {
            report.mistakes.add("The simulated system was still broken when the ticket was submitted. Always verify the fix before closing.");
        }
        if (hintsUsed > 0) {
            report.mistakes.add(hintsUsed + " hint(s) were used; hints reduce the efficiency score.");
        }
        if (commands > 25) {
            report.mistakes.add(commands + " commands were used; a more structured diagnosis would reach the answer faster.");
        }
        report.recommendedLessons.add(scenario.recommendedLesson());
        if (!report.solutionWorked) {
            report.recommendedLessons.add("Re-run this lab in Learning Mode and follow the hints step by step.");
        }
        return report;
    }
}
