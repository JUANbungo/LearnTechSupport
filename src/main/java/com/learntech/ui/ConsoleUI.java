package com.learntech.ui;

import com.learntech.ai.LabTutor;
import com.learntech.ai.MistralTutor;
import com.learntech.assessment.AssessmentEngine;
import com.learntech.assessment.SessionReport;
import com.learntech.assessment.Ticket;
import com.learntech.commands.CommandParser;
import com.learntech.commands.CommandResult;
import com.learntech.engine.SimulationEngine;
import com.learntech.progress.ProgressTracker;
import com.learntech.scenarios.Scenario;
import com.learntech.scenarios.ScenarioLibrary;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * The console frontend: main menu, scenario picker, the interactive lab loop
 * and the ticket submission workflow.
 */
public class ConsoleUI {

    private final Scanner in = new Scanner(System.in);
    private final ProgressTracker progress;
    private final AssessmentEngine assessor = new AssessmentEngine();
    private final MistralTutor mistral = MistralTutor.fromEnvironment();
    private final List<Scenario> scenarios = ScenarioLibrary.all();

    public ConsoleUI(ProgressTracker progress) {
        this.progress = progress;
    }

    public void run() {
        banner();
        while (true) {
            System.out.println();
            System.out.println("  1) Start a troubleshooting lab");
            System.out.println("  2) View my progress");
            System.out.println("  3) About and help");
            System.out.println("  4) Exit");
            System.out.print("Choose an option: ");
            String choice = in.nextLine().trim();
            if (choice.equals("1")) {
                startLab();
            } else if (choice.equals("2")) {
                System.out.println();
                System.out.println(progress.render());
            } else if (choice.equals("3")) {
                about();
            } else if (choice.equals("4") || choice.equalsIgnoreCase("exit") || choice.equalsIgnoreCase("quit")) {
                System.out.println("Goodbye. Keep calm and troubleshoot on.");
                return;
            } else {
                System.out.println("Please choose 1, 2, 3 or 4.");
            }
        }
    }

    private void banner() {
        System.out.println("=================================================================");
        System.out.println("   LearnTechSupport  -  Interactive IT Troubleshooting Academy");
        System.out.println("=================================================================");
        if (mistral.isAvailable()) {
            System.out.println(" Mistral AI tutor: CONNECTED (model: " + mistral.getModel() + ")");
        } else {
            System.out.println(" Mistral AI tutor: OFFLINE (set MISTRAL_API_KEY to enable it)");
            System.out.println(" The lab falls back to built-in hints and explanations.");
        }
        System.out.println(" Safe simulation only: nothing here touches your real computer.");
    }

    private void startLab() {
        System.out.println();
        System.out.println("Available scenarios:");
        for (int i = 0; i < scenarios.size(); i++) {
            Scenario s = scenarios.get(i);
            System.out.printf("  [%d] %-8s %-3s %-18s %s%n", i + 1, s.id(), s.level(), s.category(), s.title());
        }
        int pick = readInt("Pick a scenario number: ", 1, scenarios.size());
        if (pick < 0) {
            return;
        }
        Scenario scenario = scenarios.get(pick - 1);
        System.out.println();
        System.out.println("  1) LEARNING MODE - step-by-step guidance and AI explanations");
        System.out.println("  2) CHALLENGE MODE - no guidance, 2 hints max, efficiency scored");
        int modePick = readInt("Pick a mode: ", 1, 2);
        if (modePick < 0) {
            return;
        }
        playSession(scenario, modePick == 1 ? "LEARNING" : "CHALLENGE");
    }

    private void playSession(Scenario scenario, String mode) {
        SimulationEngine engine = new SimulationEngine();
        engine.scenario = scenario;
        scenario.applyInitialState(engine.state);
        CommandParser parser = new CommandParser(engine);
        LabTutor tutor = new LabTutor(mistral, scenario, engine, mode);
        boolean learning = mode.equals("LEARNING");
        List<String> commandLog = new ArrayList<>();
        long start = System.currentTimeMillis();

        System.out.println();
        System.out.println("-----------------------------------------------------------------");
        System.out.println(" LAB " + scenario.id() + " - " + scenario.title());
        System.out.println(" Level " + scenario.level() + " | Category: " + scenario.category() + " | Mode: " + mode);
        System.out.println("-----------------------------------------------------------------");
        System.out.println(" CUSTOMER REPORT:");
        System.out.println();
        System.out.println("   " + scenario.complaint());
        System.out.println();
        System.out.println("-----------------------------------------------------------------");
        System.out.println(" You are at the simulated Windows workstation.");
        System.out.println(" Type HELP for the available tools. Investigate the problem,");
        System.out.println(" fix it inside the simulation, then type TICKET to file your");
        System.out.println(" report. QUIT abandons the session without scoring.");
        if (learning) {
            System.out.println(" LEARNING MODE: the AI instructor comments on your commands.");
            System.out.println(" HINT gives you guided nudges at any time.");
        } else {
            System.out.println(" CHALLENGE MODE: work independently. At most 2 hints allowed.");
        }
        System.out.println("-----------------------------------------------------------------");

        while (true) {
            System.out.println();
            System.out.print("lab> ");
            if (!in.hasNextLine()) {
                break;
            }
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String lower = line.toLowerCase();
            if (lower.equals("quit") || lower.equals("exit")) {
                System.out.println("Session ended without a ticket. This attempt is not scored.");
                return;
            }
            if (lower.equals("hint")) {
                if (!learning && tutor.getHintsUsed() >= 2) {
                    System.out.println("Challenge mode: no more hints. Work it out like a real shift.");
                    continue;
                }
                System.out.println();
                System.out.println("HINT: " + tutor.hint());
                continue;
            }
            if (lower.equals("ticket")) {
                finishSession(scenario, engine, tutor, commandLog, mode, start);
                return;
            }
            CommandResult result = parser.execute(line);
            for (String out : result.output) {
                System.out.println(out);
            }
            commandLog.add(line);
            tutor.recordCommand(line, result.summary);
            if (learning && !result.summary.isEmpty() && !result.summary.equals("unknown command")) {
                String comment = tutor.explain(line, result.output);
                if (comment != null && !comment.isBlank()) {
                    System.out.println();
                    System.out.println("INSTRUCTOR: " + comment);
                }
            }
        }
    }

    private void finishSession(Scenario scenario, SimulationEngine engine, LabTutor tutor,
                               List<String> commandLog, String mode, long start) {
        Ticket ticket = new Ticket();
        System.out.println();
        System.out.println("Support ticket form - a good ticket explains what happened, what you found and what you did.");
        ticket.title = promptNonEmpty("Ticket title: ");
        ticket.rootCause = promptNonEmpty("Root cause (what caused the fault?): ");
        System.out.println("Troubleshooting steps (one per line, empty line to finish):");
        List<String> steps = new ArrayList<>();
        while (true) {
            System.out.print("  step> ");
            String step = in.nextLine().trim();
            if (step.isEmpty()) {
                break;
            }
            steps.add("- " + step);
        }
        ticket.steps = String.join(System.lineSeparator(), steps);
        ticket.resolution = promptNonEmpty("Resolution (what fixed it and how did you verify?): ");

        long elapsed = (System.currentTimeMillis() - start) / 1000;
        SessionReport report = assessor.grade(scenario, engine, ticket, commandLog, tutor.getHintsUsed(), elapsed);
        if (mistral.isAvailable()) {
            System.out.println();
            System.out.println("The senior engineer is reviewing your ticket...");
            String feedback = tutor.evaluateTicket(ticket, report);
            if (feedback != null && !feedback.isBlank()) {
                report.aiFeedback = feedback;
            }
        }
        System.out.println();
        System.out.println(report.render());
        progress.record(scenario.id(), report.overallScore, mode);
    }

    private String promptNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("(please enter something)");
        }
    }

    private int readInt(String prompt, int min, int max) {
        System.out.print(prompt);
        String line = in.nextLine().trim();
        try {
            int v = Integer.parseInt(line);
            if (v >= min && v <= max) {
                return v;
            }
        } catch (NumberFormatException e) {
            // fall through to cancel
        }
        System.out.println("Cancelled.");
        return -1;
    }

    private void about() {
        System.out.println();
        System.out.println("LearnTechSupport is a safe, simulated IT support training environment.");
        System.out.println("It teaches troubleshooting through realistic scenarios: read the ticket,");
        System.out.println("diagnose the simulated workstation with realistic command output, apply a");
        System.out.println("fix and document the resolution in a professional support ticket.");
        System.out.println();
        System.out.println("Commands available inside a lab: type HELP.");
        System.out.println("Progress is stored in progress.json next to the program.");
        System.out.println();
        System.out.println("To enable the Mistral AI tutor, set the MISTRAL_API_KEY environment");
        System.out.println("variable before starting the application.");
    }
}
