package com.learntech.commands;

import java.util.ArrayList;
import java.util.List;

/**
 * The result of executing one simulated command: realistic console output,
 * whether the simulation state changed, and a short summary used by the
 * assessment engine and the AI tutor.
 */
public class CommandResult {

    public final List<String> output = new ArrayList<>();
    public boolean stateChanged = false;
    public String summary = "";

    public void line(String text) {
        output.add(text);
    }
}
