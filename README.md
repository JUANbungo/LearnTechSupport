# LearnTechSupport - Interactive IT Troubleshooting Academy

LearnTechSupport is a Java-based training application that turns IT support education into hands-on practice. Students work inside a simulated Windows workstation, run realistic diagnostic commands, fix simulated faults and file professional support tickets. The Mistral AI tutor acts as a senior IT engineer, while the built-in simulation engine remains the single source of truth for the lab state.

> Safety: this is a pure simulation. Nothing is executed against your real operating system. Destructive commands only affect the virtual lab machine.

## Features (MVP)

- Simulated Windows workstation with a stateful command prompt
- Working commands: ipconfig (/all, /release, /renew, /flushdns), ping, nslookup, tracert, hostname, whoami, systeminfo, tasklist, taskkill, sfc /scannow, DISM, net start / net stop, sc query, netsh (address and DNS configuration) and printer management
- 5 seeded scenarios across L1 and L2 (network, printing, system performance), with a library designed to grow to 100+ scenarios (40 L1, 40 L2, 20 enterprise)
- Two training modes: Learning (guided, AI explanations) and Challenge (independent work, 2 hints max, efficiency scoring)
- Ticket submission with automated quality checks
- Mistral AI tutor: contextual hints, per-command explanations and ticket review (falls back to built-in hints when no API key is configured)
- Session reports: root cause accuracy, commands used, mistakes, time taken, ticket quality and recommended lessons
- Learning progress persisted to progress.json

## Requirements

- JDK 17 or newer
- Maven 3.8+
- Optional: a Mistral API key for the AI tutor

## Build and run

```
mvn package
java -jar target/learntechsupport-0.1.0.jar
```

To enable the Mistral AI tutor:

```
export MISTRAL_API_KEY=your_key_here      # Linux / macOS
setx MISTRAL_API_KEY your_key_here        # Windows (open a new terminal afterwards)
```

You can also choose a different model with the MISTRAL_MODEL environment variable (default: mistral-small-latest).

## How a lab works

1. Pick a scenario and a mode. You receive the customer complaint.
2. Investigate with the simulated tools. Command outputs are generated from the live simulation state, not from canned text.
3. Commands change the simulated state (renew a lease, flush DNS, kill a process, start a service, reconfigure the network).
4. Verify the fix, then type TICKET and write it up professionally.
5. You get a scored report and AI feedback. Mistral analyzes your decisions; the engine validates whether your actions actually worked.

## Architecture

| Layer | Package | Responsibility |
| --- | --- | --- |
| Frontend UI | com.learntech.ui | Console interface, menus, session loop |
| Simulation engine | com.learntech.engine | Owns the system state, connectivity model, DNS records |
| Scenario database | com.learntech.scenarios | Complaints, initial states, hints, resolution checks |
| Command parser | com.learntech.commands | Parses input, produces realistic output, applies changes |
| System state manager | com.learntech.model | Simulated adapter, DNS cache, processes, services, printers |
| Mistral AI tutor | com.learntech.ai | Structured context, hints, explanations, ticket review |
| Assessment engine | com.learntech.assessment | Scoring, mistake detection, session reports |
| Progress database | com.learntech.progress | JSON persistence of scores and attempts |

## Adding scenarios

Extend com.learntech.scenarios.Scenario and register the class in ScenarioLibrary.all(). A scenario defines the customer complaint, the initial simulated state, the root cause keywords, progressive hints, the resolution explanation and the isResolved(state) check used to validate the fix.

## Roadmap

- Grow the library to 100+ scenarios (40 L1, 40 L2, 20 enterprise)
- Virtual workstation GUI: Task Manager, Device Manager, Event Viewer, File Explorer, Active Directory simulator
- More failure domains: VPN, permissions, account lockouts, startup failures
- Adaptive difficulty driven by Mistral performance analysis

## License

MIT