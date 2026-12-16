# IT Support Automation Toolkit (Python)

A safe, local, dependency-free command line toolkit that automates the daily
work of L1/L2 support technicians and the IT desk. It never changes settings:
it reads, suggests and explains.

## What it does for you

| Command | What it automates |
| --- | --- |
| `kb search / kb show` | Finds the proven solution for a problem, with exact steps, commands, expected results and escalation rules |
| `client <ID>` | Turns any solution into a plain-language explanation and a ready client email, so users understand the fix |
| `triage` | Classifies a pasted ticket as P1-P4 and suggests matching solutions |
| `runbook <name>` | Walks you through standard workflows: morning checks, new ticket loop, L2 escalation, onboarding, offboarding, patch cycle |
| `healthcheck` | Safe read-only checks of disk, memory, DNS, internet and IP configuration |
| `draft` | Drafts a client email with Mistral AI (falls back to templates without a key) |

## Quick start

```
cd automation
python -m itsupport_kit kb list
python -m itsupport_kit kb search printer offline
python -m itsupport_kit client PRN-001
python -m itsupport_kit runbook l1-morning
python -m itsupport_kit healthcheck
```

Optional AI mode: set the environment variable MISTRAL_API_KEY before running.

## Adding solutions

Append an entry to data/solutions.json (id, title, category, level, symptoms,
quick_checks, root_causes, resolution steps with commands and expected results,
verification, client_explanation, escalate_if, est_minutes). Every technician
on the team instantly benefits from it.
