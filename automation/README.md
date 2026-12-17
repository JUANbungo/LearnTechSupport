# IT Support Automation Toolkit (Python)

A safe, local, dependency-free command line toolkit that automates the daily work of L1/L2 support technicians and the IT desk. It never changes settings: it reads, suggests, explains and drafts.

## Put the problem in, get the answer out

The core loop is now a single command. Paste whatever the client said:

```
python -m itsupport_kit solve
python -m itsupport_kit solve "printer shows offline and nothing prints"
```

You get back an automatic fix plan:

- **Plan A** - the best-matching proven solution with exact steps, commands and expected results
- **Plan B / Plan C** - the next best matches, so if one way does not work there is another way
- **Generic fallback ladder** - sign out/in, restart app, reboot, other device, other network, profile rebuild
- **Escalation rules** - exactly when to stop and hand it to L2

## Email automation

```
python -m itsupport_kit email reply
python -m itsupport_kit email wait
python -m itsupport_kit email followup
python -m itsupport_kit email info
```

Put in the client email address and a short prompt, get a ready-to-copy email between COPY markers:

- `email reply` - explains the solution in plain language (auto-uses the matching KB explanation), or gives a progress update if it is not fixed yet
- `email wait` - the fix will take long: tells the client to wait, why, and exactly when the next update comes
- `email followup` - checks in after the fix: is everything still working?
- `email info` - asks the client for the one thing you need to continue

With MISTRAL_API_KEY set, the wording is personalized by Mistral AI; without it, solid built-in templates are used. Either way the output is copy-paste ready.

## Everything else

| Command | What it automates |
| --- | --- |
| `solve` | The automatic fix plan for any pasted problem |
| `kb search / kb show` | The full proven solution for a known problem |
| `triage` | Classifies a pasted ticket as P1-P4 and suggests solutions |
| `runbook <name>` | Standard workflows: morning checks, ticket loop, L2 escalation, onboarding, offboarding, patch cycle |
| `healthcheck` | Safe read-only checks of disk, memory, DNS, internet and IP configuration |
| `draft` | Free-form client email drafting with Mistral AI |

## Quick start

```
cd automation
python -m itsupport_kit solve
python -m itsupport_kit email reply
python -m itsupport_kit runbook l1-morning
```

## Adding solutions

Append an entry to data/solutions.json (id, title, category, level, symptoms, quick_checks, root_causes, resolution steps with commands and expected results, verification, client_explanation, escalate_if, est_minutes). Every technician instantly benefits, and `solve` starts suggesting it automatically.