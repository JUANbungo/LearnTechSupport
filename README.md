# LearnTechSupport - Interactive IT Troubleshooting Academy

LearnTechSupport turns IT support education into hands-on practice, and then turns that practice into a faster real job for L1/L2 technicians and the IT desk.

Three parts:

1. **Training simulator (Java)** - students fix simulated faults on a virtual Windows workstation, guided and graded by the Mistral AI tutor.
2. **Automation toolkit (Python)** - paste the client problem, get an automatic fix plan (with alternatives if the first way fails), plus automated, ready-to-copy client emails including "please wait" updates with an ETA.
3. **logscan (C++)** - a fast, dependency-free log triage tool for spotting error patterns in seconds.

> Safety: everything here is either a pure simulation or strictly read-only diagnostics. Nothing is executed against a real operating system in the training labs, and the toolkit never changes settings.

## The core loop: problem in, answer out

```
python -m itsupport_kit solve
```

Paste whatever the client said. You get an automatic fix plan: **Plan A** with exact steps and commands, **Plan B / Plan C** from the next best solutions (so if one way does not work there is another way), a generic fallback ladder, and the escalation rules that say when to hand it to L2.

Then close the loop with the client:

```
python -m itsupport_kit email reply    # paste their email + prompt, get a copy-ready message explaining the fix
python -m itsupport_kit email wait     # fix will take long: tells the client to wait, with an exact next-update time
```

## The solution library: every problem, the easy fix, and how to explain it

[data/solutions.json](data/solutions.json) powers `solve` and the email automation: 24 proven solutions across network, printing, accounts, security, Windows, email, VPN, file services and enterprise incidents. Every entry contains:

- Symptoms and quick checks - recognize the problem fast
- Possible root causes - know where to look
- Resolution steps with exact commands and expected results - solve it easily, in order
- Verification - know it is really fixed before you close
- A plain-language `client_explanation` - make the client understand what happened
- `escalate_if` rules - know when to hand it to L2 instead of burning hours

## Quick start

### Training simulator (Java 17 + Maven)

```
mvn package
java -jar target/learntechsupport-0.1.0.jar
```

### Automation toolkit (Python 3.8+, no dependencies)

```
cd automation
python -m itsupport_kit solve
python -m itsupport_kit solve "printer shows offline and nothing prints"
python -m itsupport_kit email reply
python -m itsupport_kit email wait
python -m itsupport_kit kb show PRN-001
python -m itsupport_kit triage
python -m itsupport_kit runbook l1-morning
python -m itsupport_kit healthcheck
```

### logscan (C++17 + CMake)

```
cmake -S cpp -B cpp/build
cmake --build cpp/build
cpp/build/logscan data/logs/sample_system.log
```

## Workflow automation for the IT desk

- [Workflow runbooks](docs/RUNBOOKS.md): the L1 morning checks, the standard ticket loop, the L2 escalation path, onboarding/offboarding and the monthly patch cycle, with an escalation matrix (P1-P4).
- [Client communication playbook](docs/CLIENT_COMMUNICATION.md): five rules for making clients understand, plus templates for acknowledgment, outage updates, resolution and phishing incidents.

## Mistral AI integration

Set the environment variable MISTRAL_API_KEY to enable:

- The AI tutor in the Java simulator: contextual hints, explanations of command output and ticket review
- AI-drafted client emails in the Python toolkit (`email reply`, `email wait`, `client`, `draft`), personalized to the situation

Without a key, everything falls back to built-in hints and templates and remains fully usable.

## Architecture

| Layer | Location | Responsibility |
| --- | --- | --- |
| Frontend UI | com.learntech.ui (Java) | Console interface, menus, session loop |
| Simulation engine | com.learntech.engine (Java) | Owns the system state, connectivity model, DNS records |
| Scenario database | com.learntech.scenarios (Java) | Complaints, initial states, hints, resolution checks |
| Command parser | com.learntech.commands (Java) | Parses input, produces realistic output, applies changes |
| System state manager | com.learntech.model (Java) | Simulated adapter, DNS cache, processes, services, printers |
| Mistral AI tutor | com.learntech.ai (Java) | Structured context, hints, explanations, ticket review |
| Assessment engine | com.learntech.assessment (Java) | Scoring, mistake detection, session reports |
| Progress database | com.learntech.progress (Java) | JSON persistence of scores and attempts |
| Solution library | data/solutions.json | 24 problems with fixes, verification and client explanations |
| Auto-solver + emails | automation/itsupport_kit (Python) | Fix plans with alternatives, ticket triage, runbooks, healthchecks, copy-ready emails |
| Log triage | cpp/src/logscan.cpp | Fast severity classification and error pattern grouping |

## Roadmap

- Grow the scenario library to 100+ (40 L1, 40 L2, 20 enterprise)
- Grow the solution library with one entry per recurring ticket type
- Virtual workstation GUI: Task Manager, Device Manager, Event Viewer, File Explorer, Active Directory simulator
- Adaptive difficulty driven by Mistral performance analysis

## License

MIT