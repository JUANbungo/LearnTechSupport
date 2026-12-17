"""The automatic solver: paste the client problem, get a fix plan.

It ranks the knowledge base against the problem text, prints the primary
solution as Plan A and the next best matches as Plan B and Plan C, then adds
a generic fallback ladder for the cases where nothing specific matched, and
the escalation rules so no one burns hours alone on a lost cause."""

from . import knowledge_base as kb
from . import triage as tr

GENERIC_FALLBACKS = [
    "Sign out and back in, then retry exactly what failed.",
    "Restart the application before restarting the whole machine.",
    "Reboot the computer: this clears memory, stuck services and stale connections.",
    "Test on a different device or browser to separate the user profile from the problem.",
    "Try a different network such as a phone hotspot to separate the machine from the network path.",
    "Recreate the profile or reinstall the application as the last local step."
]


def print_plan(problem_text, limit=3):
    priority, reason = tr.classify(problem_text)
    matches = kb.search(problem_text, limit=limit)

    print("=================================================================")
    print(" AUTOMATIC FIX PLAN")
    print("=================================================================")
    print(" Suggested priority: " + priority + " (" + reason + ")")

    if not matches:
        print(" No proven solution matched this description.")
        print(" Work through the generic fallback ladder below, top to bottom.")

    plan_number = 0
    for entry, score in matches:
        plan_number += 1
        print("")
        print(" PLAN " + chr(64 + plan_number) + ": " + entry["id"] + " - " + entry["title"]
              + "  (match " + str(score) + ", approx " + str(entry.get("est_minutes", "?")) + " min)")
        for number, step in enumerate(entry.get("resolution", []), 1):
            print("   " + str(number) + ". " + step["step"])
            for command in step.get("commands", []):
                print("      command:  " + command)
            print("      expected: " + step.get("expected", ""))
        print("   Verify: " + entry.get("verification", ""))

    print("")
    print(" IF THE PLANS ABOVE DO NOT WORK - GENERIC FALLBACK LADDER:")
    for number, fallback in enumerate(GENERIC_FALLBACKS, 1):
        print("   " + str(number) + ". " + fallback)

    print("")
    print(" ESCALATION: stop and hand this to L2 if any of these apply:")
    rules = []
    for entry, score in matches:
        for rule in entry.get("escalate_if", []):
            if rule not in rules:
                rules.append(rule)
    if not rules:
        rules.append("more than 30 minutes were spent without progress")
    for rule in rules:
        print("   - " + rule)

    print("")
    print(" Turn this into a client email with: python -m itsupport_kit email reply")
