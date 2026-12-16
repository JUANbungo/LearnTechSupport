"""Ready-made workflow runbooks for the IT desk: daily routines, ticket
handling, escalations and joiner/mover/leaver processes."""

RUNBOOKS = {
    "l1-morning": {
        "title": "L1 daily morning checks",
        "description": "First 30 minutes of the shift: find problems before the users do.",
        "steps": [
            {"action": "Check the monitoring dashboard for overnight alerts", "command": None, "note": "Anything red becomes a P1/P2 ticket before users notice"},
            {"action": "Review the nightly backup report", "command": None, "note": "Every failed job gets a ticket immediately"},
            {"action": "Triage the overnight ticket queue", "command": "python -m itsupport_kit triage", "note": "Classify by priority, then match against the knowledge base"},
            {"action": "Skim system logs for error spikes", "command": "logscan data/logs/sample_system.log", "note": "Look for repeated identical errors"},
            {"action": "Check printers and consumables on each floor", "command": None, "note": None},
            {"action": "Post a short shift-start note in the team channel", "command": None, "note": None}
        ]
    },
    "l1-new-ticket": {
        "title": "L1 standard ticket workflow",
        "description": "The loop for every incoming ticket, from intake to close.",
        "steps": [
            {"action": "Acknowledge the ticket within the SLA window", "command": None, "note": "Users forgive delays, they do not forgive silence"},
            {"action": "Classify priority and find matching solutions", "command": "python -m itsupport_kit triage", "note": None},
            {"action": "Show the full solution and follow the steps", "command": "python -m itsupport_kit kb show NET-001", "note": "Replace the id with your match"},
            {"action": "Apply the least invasive fix first", "command": None, "note": "Never jump straight to reinstall or reboot-the-server"},
            {"action": "Verify with the user, not just on your side", "command": None, "note": None},
            {"action": "Document what happened, what you did and how you verified", "command": None, "note": "Use the client command for a plain-language paragraph"},
            {"action": "Escalate to L2 if the escalation rules in the KB entry apply", "command": None, "note": "Attach everything you tried and the results"}
        ]
    },
    "l2-escalation": {
        "title": "L2 escalation workflow",
        "description": "How to take over an escalated ticket without losing time.",
        "steps": [
            {"action": "Reproduce the issue yourself before touching anything", "command": None, "note": None},
            {"action": "Collect logs around the incident window", "command": "logscan path/to/logfile.log", "note": None},
            {"action": "Check what changed in the last 48 hours", "command": None, "note": "Updates, new software, group policy, network changes"},
            {"action": "Isolate the layer: link, IP, name resolution, service, application, permissions", "command": None, "note": "Test one layer at a time"},
            {"action": "Apply the known fix and verify against the KB entry", "command": "python -m itsupport_kit kb show ENT-001", "note": None},
            {"action": "Write the root cause, not just the symptom", "command": None, "note": None},
            {"action": "Feed any new knowledge back into the knowledge base", "command": None, "note": "Add a data/solutions.json entry via pull request"}
        ]
    },
    "onboarding": {
        "title": "New user onboarding",
        "description": "Everything a joiner needs on day one.",
        "steps": [
            {"action": "Create the Active Directory account and mailbox", "command": None, "note": "Naming convention: firstname.lastname"},
            {"action": "Add the account to the role-based security groups", "command": None, "note": "Least privilege: only what the role needs"},
            {"action": "Enroll MFA during the first sign-in", "command": None, "note": None},
            {"action": "Prepare and join the hardware, then map printers and drives", "command": None, "note": None},
            {"action": "Send the welcome email with first-day instructions", "command": "python -m itsupport_kit client ACC-004", "note": None}
        ]
    },
    "offboarding": {
        "title": "Leaver offboarding",
        "description": "Revoke access the same day, in this order.",
        "steps": [
            {"action": "Disable the AD account and revoke active sessions", "command": None, "note": "Do this first, everything else can follow"},
            {"action": "Convert the mailbox to shared or delegate as requested by the manager", "command": None, "note": None},
            {"action": "Remove licenses and group memberships", "command": None, "note": None},
            {"action": "Schedule hardware return and wipe", "command": None, "note": None},
            {"action": "Confirm completion to HR and the manager", "command": None, "note": None}
        ]
    },
    "patch-tuesday": {
        "title": "Monthly patch cycle",
        "description": "Safe, repeatable patching for the fleet.",
        "steps": [
            {"action": "Review the patch release notes for known issues", "command": None, "note": None},
            {"action": "Patch the pilot ring and monitor for 24 hours", "command": None, "note": None},
            {"action": "Scan pilot machines for failures", "command": "logscan data/logs/sample_system.log", "note": None},
            {"action": "Roll out ring by ring, checking failure counts between rings", "command": None, "note": None},
            {"action": "Report completion and exceptions to the team", "command": None, "note": None}
        ]
    }
}


def list_runbooks():
    print("Available runbooks:")
    for key, runbook in RUNBOOKS.items():
        print("  " + key + " - " + runbook["title"])


def print_runbook(name):
    runbook = RUNBOOKS.get(name)
    if runbook is None:
        print("Unknown runbook: " + name)
        list_runbooks()
        return
    print("=================================================================")
    print("RUNBOOK: " + runbook["title"])
    print(runbook["description"])
    print("=================================================================")
    for number, step in enumerate(runbook["steps"], 1):
        print("  [ ] " + str(number) + ". " + step["action"])
        if step.get("command"):
            print("        tool: " + step["command"])
        if step.get("note"):
            print("        note: " + step["note"])
