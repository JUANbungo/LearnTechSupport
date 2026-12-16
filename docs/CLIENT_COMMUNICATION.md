# Client Communication Playbook

The difference between a tolerated IT desk and a trusted one is usually not
speed of fix, it is clarity of communication. Every solution in
data/solutions.json carries a client_explanation field written in plain
language. Use `python -m itsupport_kit client <ID>` to get it plus a ready
email, personalized by Mistral when an API key is configured.

## Five rules for explaining technical work to clients

1. Lead with impact: is it fixed, when is it fixed, what can they do now.
2. Use everyday analogies instead of jargon (an IP address is a phone number, DNS is a phone book, a queue is a line of people).
3. One cause per sentence. Users do not need the packet path, they need the story.
4. Always say what happens next and how they reach us if it returns.
5. Never blame the user. Even when they clicked the phishing link, thank them for reporting it.

## Templates

### Acknowledgment (send within minutes)

    Hello, thank you for reporting this. I have picked up your ticket and I
    am looking into it now. I will update you by <TIME> with what I found,
    sooner if we fix it first.

### During an outage

    Quick update: we found the cause (<PLAIN CAUSE>) and our team is working
    on it right now. Next update by <TIME>, or sooner if anything changes.
    You do not need to do anything on your side.

### Resolution

    Good news: this is resolved. <PLAIN EXPLANATION FROM THE KB ENTRY>.
    Please reply to this email if anything is still not right and we will
    continue immediately.

### Phishing / security (care and no blame)

    The email you received was fake, designed to steal login details. You
    did exactly the right thing by reporting it instead of clicking. We
    removed it from every mailbox and blocked the sender. If you did enter
    your password anywhere, call me now so we can secure your account
    together in two minutes.