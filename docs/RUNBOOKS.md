# Workflow Runbooks for L1/L2 Support

These runbooks turn the daily IT desk routine into a repeatable, teachable
workflow. View any of them inside the toolkit with:

    python -m itsupport_kit runbook <name>

Runbooks: l1-morning, l1-new-ticket, l2-escalation, onboarding, offboarding, patch-tuesday

## The L1 loop (use for every ticket)

1. Acknowledge within the SLA window.
2. Triage: paste the ticket into `python -m itsupport_kit triage` to get a priority and matching solutions.
3. Open the best match with `kb show <ID>` and follow the steps exactly.
4. Apply the least invasive fix first. Reinstalling or rebooting a server is never a first step.
5. Verify with the user, not just from your own desk.
6. Document: what happened, what you did, how you verified. Use `client <ID>` for the plain-language paragraph.
7. Escalate using the `escalate_if` rules on the KB entry, attaching everything you tried.

## Escalation matrix

| Priority | Example | First response | Escalate to L2 after |
| --- | --- | --- | --- |
| P1 Critical | Site outage, ransom note, data loss | Immediately, phone | 15 minutes |
| P2 High | One user fully blocked, locked out, no printing | 15 minutes | 2 hours of progress |
| P3 Normal | Single-user glitch, slow machine | 4 hours | 1 business day |
| P4 Low | How-to question, access request | 1 business day | Not applicable, route to request queue |

## Automation map: which tool for which step

| Workflow step | Tool |
| --- | --- |
| Prioritize the ticket | `python -m itsupport_kit triage` |
| Find the proven fix | `python -m itsupport_kit kb search <keywords>` |
| Follow the runbook | `python -m itsupport_kit runbook l1-new-ticket` |
| Spot error patterns in logs | `cpp/build/logscan <logfile>` |
| Explain the fix to the client | `python -m itsupport_kit client <ID>` |
| Check a machine safely | `python -m itsupport_kit healthcheck` |