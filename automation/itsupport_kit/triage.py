"""Ticket triage: prioritize incoming tickets and suggest known solutions."""

from . import knowledge_base as kb

P1_KEYWORDS = [
    "outage", "server down", "site down", "multiple users", "all users",
    "cannot work", "production", "data loss", "ransom", "breach", "security incident"
]
P2_KEYWORDS = [
    "urgent", "asap", "deadline", "locked out", "cannot print", "cannot login",
    "cannot sign in", "today", "meeting", "not working"
]
P4_KEYWORDS = [
    "question", "how do i", "how to", "when possible", "whenever", "request", "fyi"
]


def classify(text):
    lowered = text.lower()
    for word in P1_KEYWORDS:
        if word in lowered:
            return ("P1 - Critical", "matches urgent keyword: " + word)
    for word in P4_KEYWORDS:
        if word in lowered and not any(w in lowered for w in P2_KEYWORDS):
            return ("P4 - Low", "reads as a request or question: " + word)
    for word in P2_KEYWORDS:
        if word in lowered:
            return ("P2 - High", "matches keyword: " + word)
    return ("P3 - Normal", "standard single-user issue")


def suggest(text, limit=3):
    return kb.search(text, limit=limit)
