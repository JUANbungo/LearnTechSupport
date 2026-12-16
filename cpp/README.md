# logscan (C++17)

A fast, dependency-free log triage tool for support engineers. It reads log
files, classifies every line (CRITICAL / ERROR / WARN / INFO), groups repeated
error patterns so "attempt 3" and "attempt 4" count as one root cause, and
prints a shift-ready verdict. Strictly read-only.

## Build

```
cmake -S cpp -B cpp/build
cmake --build cpp/build
```

## Use

```
cpp/build/logscan data/logs/sample_system.log
cpp/build/logscan /var/log/syslog server1.log
```

## Why it helps on the desk

- Paste the output straight into an escalated ticket as evidence
- Spot a failing disk or authentication loop in seconds instead of scrolling
- Run it on the L1 morning runbook (see automation runbook l1-morning)
