package com.learntech.ai;

import com.learntech.assessment.SessionReport;
import com.learntech.assessment.Ticket;
import com.learntech.engine.SimulationEngine;
import com.learntech.scenarios.Scenario;

import java.util.ArrayList;
import java.util.List;

/**
 * The AI senior engineer and instructor. Mistral analyzes the student's
 * decisions from structured context; the local simulation engine always stays
 * the single source of truth for the lab state and validates every action.
 */
public class LabTutor {

    private static final String SYSTEM_PROMPT =
        "You are a senior IT support engineer and instructor inside LearnTechSupport, "
        + "a training simulator. You coach IT students through simulated troubleshooting labs. "
        + "Be concise, practical and encouraging. The local simulation engine is the only source "
        + "of truth for the lab state; you never claim to change it yourself and you never claim "
        + "a command succeeded unless the simulator output says so.";

    private final MistralTutor mistral;
    private final Scenario scenario;
    private final SimulationEngine engine;
    private final String mode;
    private final List<String> commandHistory = new ArrayList<>();
    private int hintsUsed = 0;

    public LabTutor(MistralTutor mistral, Scenario scenario, SimulationEngine engine, String mode) {
        this.mistral = mistral;
        this.scenario = scenario;
        this.engine = engine;
        this.mode = mode;
    }

    public void recordCommand(String command, String summary) {
        commandHistory.add(command + "  ->  " + summary);
        if (commandHistory.size() > 20) {
            commandHistory.remove(0);
        }
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    /** Contextual hint. In Mistral mode the nudge is adapted to the student's progress. */
    public String hint() {
        List<String> hints = scenario.hints();
        if (hintsUsed >= hints.size()) {
            return "All hints for this scenario are used. Finish the investigation and submit your ticket with TICKET.";
        }
        String local = hints.get(hintsUsed);
        hintsUsed++;
        if (mistral.isAvailable()) {
            String prompt = context() + System.lineSeparator()
                + "The student asks for a hint (hint " + hintsUsed + " of " + hints.size() + ")." + System.lineSeparator()
                + "Local hint to adapt: " + local + System.lineSeparator()
                + "Rewrite it as a short Socratic nudge of at most 3 sentences that fits what the student has done so far. Do not give away the full solution.";
            String answer = mistral.chat(List.of(
                new MistralTutor.ChatMessage("system", SYSTEM_PROMPT),
                new MistralTutor.ChatMessage("user", prompt)));
            if (answer != null) {
                return answer;
            }
        }
        return local;
    }

    /** Learning mode: short explanation of what the last command output means. */
    public String explain(String command, List<String> output) {
        if (!mistral.isAvailable() || output.isEmpty()) {
            return null;
        }
        List<String> last = output.subList(Math.max(0, output.size() - 15), output.size());
        String prompt = context() + System.lineSeparator()
            + "The student just ran this command: " + command + System.lineSeparator()
            + "The simulator produced this output:" + System.lineSeparator()
            + String.join(System.lineSeparator(), last) + System.lineSeparator()
            + "In at most 3 sentences, explain what this output tells the student about the problem. "
            + "Do not reveal the final root cause or the complete fix.";
        return mistral.chat(List.of(
            new MistralTutor.ChatMessage("system", SYSTEM_PROMPT),
            new MistralTutor.ChatMessage("user", prompt)));
    }

    /** Final QA review of the submitted ticket, appended to the session report. */
    public String evaluateTicket(Ticket ticket, SessionReport report) {
        if (!mistral.isAvailable()) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        parts.add(context());
        parts.add("STUDENT TICKET:");
        parts.add(ticket.render());
        parts.add("AUTOMATED SCORES: overall " + report.overallScore + "/100; root cause " + report.rootCauseScore
            + "/40; problem resolved: " + report.solutionWorked + "; ticket quality " + report.ticketScore
            + "/20; efficiency " + report.efficiencyScore + "/15; hints used: " + report.hintsUsed
            + "; commands used: " + report.commandsUsed.size() + ".");
        parts.add("As the reviewing senior engineer, give short feedback (max 150 words) with three parts: "
            + "1) whether the root cause analysis is correct and complete, 2) one thing the student did well, "
            + "3) one concrete improvement for the next ticket.");
        String prompt = String.join(System.lineSeparator(), parts);
        return mistral.chat(List.of(
            new MistralTutor.ChatMessage("system", SYSTEM_PROMPT),
            new MistralTutor.ChatMessage("user", prompt)));
    }

    /** Structured context handed to the AI: scenario, state, command history. */
    private String context() {
        List<String> parts = new ArrayList<>();
        parts.add("SCENARIO: " + scenario.id() + " - " + scenario.title()
            + " (level " + scenario.level() + ", mode " + mode + ")");
        parts.add("CUSTOMER COMPLAINT: " + scenario.complaint());
        parts.add("CURRENT SIMULATED STATE:");
        parts.add(engine.stateSummary());
        parts.add("RECENT COMMAND HISTORY (oldest first):");
        parts.add(commandHistory.isEmpty() ? "(none yet)" : String.join(System.lineSeparator(), commandHistory));
        return String.join(System.lineSeparator(), parts);
    }
}
