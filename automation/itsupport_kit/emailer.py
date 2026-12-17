"""Email automation: generate ready-to-copy client emails for every stage of
a ticket. Paste the client email address and a short prompt, get a professional
message that explains the solution in plain language - or tells the client to
wait, with a clear next update time."""

from . import knowledge_base as kb
from . import ai_draft as ai


def ask(label, required=False):
    while True:
        value = input(label).strip()
        if value or not required:
            return value
        print("(this is needed to continue)")


def ask_multiline(label):
    print(label + " (finish with an empty line):")
    lines = []
    while True:
        line = input()
        if not line.strip():
            break
        lines.append(line)
    return " ".join(lines)


def shorten(text, size=60):
    text = " ".join(text.split())
    if len(text) <= size:
        return text
    return text[:size - 3] + "..."


def client_name(name):
    return name if name else "there"


def print_email(to_addr, subject, body):
    print("")
    print("-------------------- COPY FROM HERE --------------------")
    print("To: " + to_addr)
    print("Subject: " + subject)
    print("")
    print(body)
    print("--------------------- COPY TO HERE ---------------------")
    print(" Paste the block above straight into your mail client.")


def list_templates():
    print("Automated email commands:")
    print("  email reply     - answer to the client: solution explained, or progress update")
    print("  email wait      - the fix will take long: tell the client to wait, with an ETA")
    print("  email followup  - check in after the fix: is everything working?")
    print("  email info      - you need something from the client to continue")
    print("  email templates - this list")


def template_reply(problem_summary, explanation, resolved, eta, tech_name):
    if resolved:
        status = "Good news: this is now resolved."
        closing = "If anything is still not working, just reply to this email and we will continue right away."
    else:
        status = "We are actively working on it."
        closing = "Next update: " + eta + ", or sooner if anything changes. You do not need to do anything on your side."
    lines = [
        "Hello {name},",
        "",
        "Thank you for reporting this. Here is where things stand:",
        "",
        "Your request: " + problem_summary,
        "",
        status,
        "",
        explanation,
        "",
        closing,
        "",
        "Kind regards,",
        tech_name if tech_name else "IT Support Team"
    ]
    return chr(10).join(lines)


def template_wait(problem_summary, reason, eta, tech_name):
    lines = [
        "Hello {name},",
        "",
        "A quick update on your request: " + problem_summary,
        "",
        "Good news first: we found the cause and it is being worked on right now.",
        "This one takes a bit longer than usual because: " + reason,
        "",
        "What this means for you: no action is needed. We will keep working on it",
        "in the background and send you the next update by " + eta + ".",
        "",
        "We are sorry for the wait, and we will keep you informed the whole way.",
        "",
        "Kind regards,",
        tech_name if tech_name else "IT Support Team"
    ]
    return chr(10).join(lines)


def template_followup(problem_summary, tech_name):
    lines = [
        "Hello {name},",
        "",
        "Following up on your request: " + problem_summary,
        "",
        "We closed the ticket a little while ago. Is everything still working",
        "as expected? If anything came back or is not quite right, just reply",
        "to this email and we will pick it up immediately.",
        "",
        "Kind regards,",
        tech_name if tech_name else "IT Support Team"
    ]
    return chr(10).join(lines)


def template_info(problem_summary, question, tech_name):
    lines = [
        "Hello {name},",
        "",
        "To fix your request (" + problem_summary + ") we need one quick thing:",
        "",
        question,
        "",
        "As soon as you send this over, we can continue right away.",
        "",
        "Kind regards,",
        tech_name if tech_name else "IT Support Team"
    ]
    return chr(10).join(lines)


def reply_flow():
    print("EMAIL AUTOMATION - REPLY TO THE CLIENT")
    to_addr = ask("Client email address: ", required=True)
    name = ask("Client name (optional, Enter to skip): ")
    problem = ask_multiline("Problem (paste what the client reported)")
    if not problem:
        print("No problem text entered.")
        return
    answered = ask("Is the problem already fixed? (y/n): ").lower()
    resolved = answered.startswith("y")
    eta = "" if resolved else ask("Next update time (for example: in 2 hours): ")

    entry = None
    matches = kb.search(problem, limit=1)
    if matches:
        pick = ask("Use the knowledge base solution " + matches[0][0]["id"] + " ("
                   + matches[0][0]["title"] + ")? (y/n): ").lower()
        if pick.startswith("y"):
            entry = matches[0][0]
    if entry is not None:
        explanation = entry["client_explanation"]
    else:
        explanation = ask_multiline("Explain the fix or status in plain words")
    tech_name = ask("Your name (optional, Enter for IT Support Team): ")

    body = None
    if ai.available():
        body = ai.draft_reply_email(problem, explanation, resolved, eta)
        if body is not None:
            print(" (drafted with Mistral AI)")
    if body is None:
        body = template_reply(problem, explanation, resolved, eta, tech_name)
        body = body.replace("{name}", client_name(name))

    if resolved:
        subject = "Resolved: " + shorten(problem, 50)
    else:
        subject = "Update on your request: " + shorten(problem, 50)
    print_email(to_addr, subject, body)


def wait_flow():
    print("EMAIL AUTOMATION - TELL THE CLIENT TO WAIT (WITH AN ETA)")
    to_addr = ask("Client email address: ", required=True)
    name = ask("Client name (optional, Enter to skip): ")
    problem = ask_multiline("Problem (short summary of the request)")
    reason = ask("Why does it take longer (one plain sentence): ")
    eta = ask("Next update time (for example: tomorrow at 9:00 AM): ", required=True)
    tech_name = ask("Your name (optional, Enter for IT Support Team): ")

    body = None
    if ai.available():
        body = ai.draft_waiting_email(problem, reason, eta)
        if body is not None:
            print(" (drafted with Mistral AI)")
    if body is None:
        body = template_wait(problem, reason, eta, tech_name)
        body = body.replace("{name}", client_name(name))

    subject = "Your request needs more time - next update " + eta
    print_email(to_addr, subject, body)


def followup_flow():
    print("EMAIL AUTOMATION - FOLLOW UP AFTER THE FIX")
    to_addr = ask("Client email address: ", required=True)
    name = ask("Client name (optional, Enter to skip): ")
    problem = ask_multiline("What was the request about")
    tech_name = ask("Your name (optional, Enter for IT Support Team): ")

    body = template_followup(problem, tech_name).replace("{name}", client_name(name))
    subject = "Is everything working again? " + shorten(problem, 40)
    print_email(to_addr, subject, body)


def info_flow():
    print("EMAIL AUTOMATION - ASK THE CLIENT FOR INFORMATION")
    to_addr = ask("Client email address: ", required=True)
    name = ask("Client name (optional, Enter to skip): ")
    problem = ask_multiline("What is the request about")
    question = ask_multiline("What do you need from the client")
    tech_name = ask("Your name (optional, Enter for IT Support Team): ")

    body = template_info(problem, question, tech_name).replace("{name}", client_name(name))
    subject = "One quick thing so we can fix your request faster"
    print_email(to_addr, subject, body)
