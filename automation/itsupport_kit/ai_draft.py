"""Mistral AI integration: drafts client emails in plain language and falls
back to solid templates when no API key is configured."""

import json
import os
import urllib.request

API_URL = "https://api.mistral.ai/v1/chat/completions"

SYSTEM = (
    "You are a senior IT support engineer writing to a non-technical client. "
    "Use plain language and no jargon. Be warm, factual and brief. "
    "Structure: what happened, what we did, what happens next."
)


def available():
    return bool(os.environ.get("MISTRAL_API_KEY"))


def chat(user_prompt):
    key = os.environ.get("MISTRAL_API_KEY")
    if not key:
        return None
    try:
        body = json.dumps({
            "model": os.environ.get("MISTRAL_MODEL", "mistral-small-latest"),
            "temperature": 0.4,
            "max_tokens": 400,
            "messages": [
                {"role": "system", "content": SYSTEM},
                {"role": "user", "content": user_prompt}
            ]
        }).encode("utf-8")
        request = urllib.request.Request(
            API_URL,
            data=body,
            headers={"Authorization": "Bearer " + key, "Content-Type": "application/json"},
            method="POST"
        )
        with urllib.request.urlopen(request, timeout=30) as response:
            data = json.loads(response.read().decode("utf-8"))
            return data["choices"][0]["message"]["content"].strip()
    except Exception:
        return None


def draft_reply_email(problem_summary, explanation, resolved, eta):
    if resolved:
        instruction = (
            "Write a short client email (max 130 words) telling the client the issue is resolved. "
            "Problem: " + problem_summary + ". "
            "Plain explanation to reuse: " + explanation + ". "
            "End by inviting the client to reply if anything is still wrong."
        )
    else:
        instruction = (
            "Write a short client email (max 130 words) giving a progress update. "
            "Problem: " + problem_summary + ". "
            "Status to reuse: " + explanation + ". "
            "Promise the next update at: " + eta + ". "
            "Reassure the client that no action is needed on their side."
        )
    return chat(instruction)


def draft_waiting_email(problem_summary, reason, eta):
    instruction = (
        "Write a short client email (max 130 words) explaining that their request "
        "(" + problem_summary + ") needs more time. The reason, in plain language: " + reason + ". "
        "Promise the next update at: " + eta + ". Be honest about the delay, reassure the client, "
        "and make clear they do not need to do anything."
    )
    return chat(instruction)


def draft_client_email(entry, context):
    prompt = (
        "Write a short client email (max 120 words) about this resolved issue. "
        "Issue: " + entry["title"] + ". "
        "Plain explanation to reuse: " + entry["client_explanation"] + ". "
        "Extra context from the technician: " + (context or "none") + ". "
        "End by inviting the client to reply if anything is still wrong."
    )
    return chat(prompt)


def draft_situation_email(context):
    return chat("Write a short client email (max 120 words) about this IT support situation: " + context)


def fallback_email(entry):
    lines = [
        "Hello,",
        "",
        "Thank you for your patience. Here is a short summary of your request: " + entry["title"] + ".",
        "",
        "What happened: " + entry["client_explanation"],
        "",
        "What we did: followed our standard resolution procedure for this issue.",
        "",
        "What happens next: please reply to this email if anything is still not working, and we will continue right away.",
        "",
        "Kind regards,",
        "IT Support Team"
    ]
    return chr(10).join(lines)


def fallback_situation_email(context):
    lines = [
        "Hello,",
        "",
        "Thank you for contacting IT support. We received your message and we are working on it:",
        context,
        "",
        "We will keep you updated until it is resolved.",
        "",
        "Kind regards,",
        "IT Support Team"
    ]
    return chr(10).join(lines)
