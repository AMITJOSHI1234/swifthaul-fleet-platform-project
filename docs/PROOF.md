# Proof of the 5 acceptance scenarios

(Amit and Minakshi fill this in together during the final integration; Anshul can check it against his reference branch. Put screenshots next to this file in `docs/`.)

| # | Scenario | Result (OK / not OK) | Evidence (screenshot or log lines) |
|---|---|---|---|
| 1 | Plan, start, complete, then maintenance row appears | | |
| 2 | Same Idempotency-Key, expired licence, past date | | |
| 3 | Exactly 10000 km, then alert, then vehicle SERVICE_DUE | | |
| 4 | Duplicate message is skipped (message.duplicate WARN) | | |
| 5 | Poison message, then 3 retries, then ERROR message.failed, then ActiveMQ.DLQ | | |
