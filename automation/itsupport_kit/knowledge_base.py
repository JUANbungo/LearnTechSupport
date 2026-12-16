"""Solution knowledge base: every problem ships with steps, verification,
an easy plain-language explanation for the client, and escalation rules."""

import json
from pathlib import Path

_DATA = Path(__file__).resolve().parent.parent.parent / "data" / "solutions.json"


def load_all():
    with open(_DATA, "r", encoding="utf-8") as handle:
        return json.load(handle)


def get(solution_id):
    for entry in load_all():
        if entry["id"].lower() == solution_id.lower():
            return entry
    return None


def search(query, limit=5):
    words = [w for w in query.lower().replace(",", " ").split() if len(w) > 2]
    scored = []
    for entry in load_all():
        haystack = " ".join([
            entry["id"], entry["title"], entry["category"], entry["level"],
            " ".join(entry.get("symptoms", [])),
            " ".join(entry.get("root_causes", []))
        ]).lower()
        score = 0
        for word in words:
            if word in haystack:
                score += 1
        if score > 0:
            scored.append((entry, score))
    scored.sort(key=lambda pair: pair[1], reverse=True)
    return scored[:limit]


def print_entry(entry):
    print("=================================================================")
    print(entry["id"] + "  [" + entry["level"] + "] " + entry["title"])
    print("Category: " + entry["category"] + "   Estimated time: " + str(entry.get("est_minutes", "?")) + " min")
    print("=================================================================")
    print("Symptoms:")
    for symptom in entry.get("symptoms", []):
        print("  - " + symptom)
    print("Quick checks:")
    for check in entry.get("quick_checks", []):
        print("  - " + check)
    print("Possible root causes:")
    for cause in entry.get("root_causes", []):
        print("  - " + cause)
    print("Resolution steps:")
    for number, step in enumerate(entry.get("resolution", []), 1):
        print("  " + str(number) + ". " + step["step"])
        for command in step.get("commands", []):
            print("       command:  " + command)
        print("       expected: " + step.get("expected", ""))
    print("Verification: " + entry.get("verification", ""))
    print("Escalate to L2 if: " + "; ".join(entry.get("escalate_if", [])))
    print("Client explanation: " + entry.get("client_explanation", ""))
