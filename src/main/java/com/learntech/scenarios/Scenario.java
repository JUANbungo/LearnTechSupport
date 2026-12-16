package com.learntech.scenarios;

import com.learntech.model.SystemState;

import java.util.List;

/**
 * A troubleshooting scenario: complaint, initial state, root cause knowledge,
 * progressive hints and the check that validates the student's fix.
 */
public abstract class Scenario {

    public abstract String id();

    public abstract String title();

    /** L1, L2 or ENTERPRISE. */
    public abstract String level();

    public abstract String category();

    public abstract String complaint();

    /** Corrupts the baseline workstation to create the fault. */
    public abstract void applyInitialState(SystemState state);

    /** The simulation engine uses this to validate the fix; the AI never does. */
    public abstract boolean isResolved(SystemState state);

    public abstract List<String> rootCauseKeywords();

    public abstract List<String> hints();

    public abstract String solutionExplanation();

    public abstract String recommendedLesson();
}
