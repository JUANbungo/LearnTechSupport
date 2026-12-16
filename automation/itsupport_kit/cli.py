"""Command line interface of the IT support automation toolkit.

Usage examples:
  python -m itsupport_kit kb list
  python -m itsupport_kit kb search printer offline
  python -m itsupport_kit kb show PRN-001
  python -m itsupport_kit client PRN-001
  python -m itsupport_kit triage
  python -m itsupport_kit runbook l1-morning
  python -m itsupport_kit healthcheck
  python -m itsupport_kit draft --solution PRN-001
"""

import argparse

from . import knowledge_base as kb
from . import runbooks as rb
from . import triage as tr
from . import healthcheck as hc
from . import ai_draft as ai


def cmd_kb(args):
    if args.action == "list":
        entries = kb.load_all()
        print(str(len(entries)) + " solutions in the knowledge base:")
        for entry in entries:
            print("  " + entry["id"] + "  [" + entry["level"] + "] " + entry["title"])
    elif args.action == "search":
        query = " ".join(args.query)
        matches = kb.search(query)
        if not matches:
            print("No matching solutions. Try different keywords.")
            return
        print("Top matches for: " + query)
        for entry, score in matches:
            print("  " + entry["id"] + "  (match " + str(score) + ")  " + entry["title"])
        print("Show details with: python -m itsupport_kit kb show " + matches[0][0]["id"])
    else:
        entry = kb.get(args.query[0] if args.query else "")
        if entry is None:
            print("Unknown solution id. Use: python -m itsupport_kit kb list")
            return
        kb.print_entry(entry)


def cmd_client(args):
    entry = kb.get(args.id)
    if entry is None:
        print("Unknown solution id: " + args.id)
        return
    print()
    print("PLAIN-LANGUAGE EXPLANATION FOR THE CLIENT:")
    print("  " + entry["client_explanation"])
    print()
    if ai.available():
        print("Drafting a personalized email with Mistral...")
        email = ai.draft_client_email(entry, args.context)
        if email is None:
            email = ai.fallback_email(entry)
    else:
        print("MISTRAL_API_KEY is not set; using the built-in template.")
        email = ai.fallback_email(entry)
    print()
    print(email)


def cmd_triage(args):
    print("Paste the ticket text (finish with an empty line):")
    lines = []
    while True:
        try:
            line = input()
        except EOFError:
            break
        if not line.strip():
            break
        lines.append(line)
    text = " ".join(lines)
    if not text:
        print("No ticket text entered.")
        return
    priority, reason = tr.classify(text)
    print()
    print("Suggested priority: " + priority + " (" + reason + ")")
    matches = tr.suggest(text)
    if matches:
        print("Likely solutions:")
        for entry, score in matches:
            print("  " + entry["id"] + "  " + entry["title"] + "  (match " + str(score) + ")")
    else:
        print("No strong knowledge base match; consider escalation to L2.")


def cmd_runbook(args):
    if args.name == "list":
        rb.list_runbooks()
        return
    rb.print_runbook(args.name)


def cmd_healthcheck(args):
    hc.run()


def cmd_draft(args):
    entry = kb.get(args.solution) if args.solution else None
    print("Describe the situation (finish with an empty line):")
    lines = []
    while True:
        try:
            line = input()
        except EOFError:
            break
        if not line.strip():
            break
        lines.append(line)
    context = " ".join(lines)
    if not ai.available():
        print()
        print("MISTRAL_API_KEY is not set; using the built-in template.")
    if entry is not None:
        email = ai.draft_client_email(entry, context) if ai.available() else ai.fallback_email(entry)
    else:
        email = ai.draft_situation_email(context) if ai.available() else ai.fallback_situation_email(context)
    print()
    print(email)


def main():
    parser = argparse.ArgumentParser(
        prog="itsupport_kit",
        description="L1/L2 IT support workflow automation toolkit (safe, local, no admin changes)"
    )
    sub = parser.add_subparsers(dest="command")

    p_kb = sub.add_parser("kb", help="search the solution knowledge base")
    p_kb.add_argument("action", choices=["list", "search", "show"])
    p_kb.add_argument("query", nargs="*", default=[])
    p_kb.set_defaults(func=cmd_kb)

    p_client = sub.add_parser("client", help="plain-language explanation and client email for a solution")
    p_client.add_argument("id")
    p_client.add_argument("--context", default="")
    p_client.set_defaults(func=cmd_client)

    p_triage = sub.add_parser("triage", help="prioritize a pasted ticket and suggest solutions")
    p_triage.set_defaults(func=cmd_triage)

    p_run = sub.add_parser("runbook", help="show an L1/L2 workflow runbook (runbook list first)")
    p_run.add_argument("name", nargs="?", default="list")
    p_run.set_defaults(func=cmd_runbook)

    p_health = sub.add_parser("healthcheck", help="safe read-only checks of this machine")
    p_health.set_defaults(func=cmd_healthcheck)

    p_draft = sub.add_parser("draft", help="draft a client email with Mistral AI")
    p_draft.add_argument("--solution", dest="solution", default=None)
    p_draft.set_defaults(func=cmd_draft)

    args = parser.parse_args()
    if not getattr(args, "func", None):
        parser.print_help()
        return
    args.func(args)


if __name__ == "__main__":
    main()
