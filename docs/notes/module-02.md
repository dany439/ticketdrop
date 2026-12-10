# Module 2: Prove it

## 1. Why does an index on (event_id, created_at) help "orders for one event, newest first" but not "all orders since Monday"?

The index is sorted by event_id first, then by created_at inside each event. For one event, Postgres goes straight to that event's section of the index, and the orders there are already sorted by creation date, so we get the newest automatically.

"All orders since Monday" doesn't filter on an event at all, it only needs the order date. Since created_at is only the second column, Monday's orders are scattered across every event's section, so the index can't narrow anything down and doesn't help.

## 2. Why is the conditional UPDATE safe without an explicit lock?

The UPDATE locks the row it writes by itself (other writes wait, reads are still allowed), and it checks the availability and writes in the same statement (`WHERE sold < capacity`), so there's no gap between reading and writing.

If B has to wait for A's lock, then once A commits, Postgres rechecks B's WHERE against A's new value before writing. B sees sold = capacity, the condition fails, and it gets `UPDATE 0`. So we avoid two confirmations for the last seat.

## 3. Which anomaly does Read Committed still allow, and did your experiment show it?

The lost update. Two transactions read the same value, each computes its write from that old read, and the second write overwrites the first, so it looks like only one update happened. Read Committed allows it because every statement only sees committed data, but the data can change between my SELECT and my UPDATE since they're separate statements.

Yes, run 1 showed it: A and B both read "1 seat left", both wrote sold = capacity, and both thought they got the last seat, but sold only went up once.
