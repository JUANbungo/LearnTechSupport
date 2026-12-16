package com.learntech.assessment;

/**
 * The support ticket the student writes at the end of a lab.
 */
public class Ticket {

    public String title = "";
    public String rootCause = "";
    public String steps = "";
    public String resolution = "";

    public String render() {
        return "Title: " + title
            + " | Root cause: " + rootCause
            + " | Steps: " + steps
            + " | Resolution: " + resolution;
    }
}
