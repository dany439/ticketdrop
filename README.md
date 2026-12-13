This is a ticket drop project, to learn and practice spring boot more

COMMANDS I USE
docker compose down -v
docker compose up -d   
docker compose ps       

.\mvnw.cmd -v     
.\mvnw.cmd clean compile

to run the database:
docker compose up -d
and then run the code:
.\mvnw.cmd spring-boot:run

Swagger Url:
http://localhost:8080/swagger-ui/index.html#/

## Module 2: SQL by hand

The database files are in `db/` (mounted into the container at `/db`):

- `schema.sql`: the 9 tables with their constraints and indexes (drops and recreates everything, safe to rerun)
- `seed.sql`: fake data, 200 events and about 200k tickets
- `queries.sql`: the 8 report queries

Run them in order:

```
docker compose exec db psql -U ticketdrop -d ticketdrop -v ON_ERROR_STOP=1 -f /db/schema.sql
docker compose exec db psql -U ticketdrop -d ticketdrop -v ON_ERROR_STOP=1 -f /db/seed.sql
docker compose exec db psql -U ticketdrop -d ticketdrop -v ON_ERROR_STOP=1 -f /db/queries.sql
```

### Schema decisions

- Every table has a uuid id. Names and emails are UNIQUE, not primary keys, because they can change.
- Statuses are `text` + `CHECK`, not Postgres enums, so adding a value later is easy. Every status is also NOT NULL, because a CHECK lets NULL through.
- `ticket_tiers.sold` duplicates what I could count from `tickets`. I keep it on purpose: it's the one row to lock or conditionally update so a tier can't be oversold, and `CHECK (sold <= capacity)` guards it. Buying a seat must bump `sold` and insert the tickets in the same transaction.
- Money is never deleted. Orders, order items and tickets block deletes of their parents. The one exception: deleting a user sets `orders.user_id` to NULL, so the order stays for the accounts. A user's holds are deleted with them.

### Indexes (EXPLAIN ANALYZE)

| Query | Before | Change | After | What changed in the plan |
| --- | --- | --- | --- | --- |
| 8. Each customer's most recent order | 70 ms | index `orders (user_id, order_date DESC)` | 40 ms | The `Sort` (spilling 5 MB to disk) is gone; orders are read already sorted |
| 8. Same, rewritten with `CROSS JOIN LATERAL ... LIMIT 1` | 10,929 ms without the index | same index | 8.5 ms | One index jump per customer (`rows=1 loops=5060`) instead of reading all 80k orders |
| 4. Customers with 3+ events | 117 ms | indexes on the FK columns | ~110 ms (ignored) | No change: the query needs all 80k sales, so hash joins over whole tables beat any index |

What I learned: an index only helps when a query needs a slice of a big table (or needs it in an order the index already has). Query 4 reads everything by design; the real fix for a report like that would be precomputing it (a materialized view), not an index.

### Oversell experiment

Two psql sessions (A and B), one tier with exactly 1 seat left, both trying to buy it.

1. **Read, then write (no lock).** Both sessions read "1 seat left", both wrote `sold = capacity`, both committed. No error, and even the CHECK passed, but two people got one seat. This is the lost update, and Read Committed doesn't stop it.
2. **`SELECT ... FOR UPDATE`.** B froze on its SELECT until A committed, then read A's new value (sold = capacity), so it could see the tier was sold out and refuse.
3. **Conditional UPDATE** (`SET sold = sold + 1 WHERE id = ? AND sold < capacity`). B froze on its UPDATE until A committed, then got `UPDATE 0`. The UPDATE locks the row by itself, and after waiting Postgres re-checks the WHERE against the new row, so the check and the write can't be split.

Both 2 and 3 fix it. 3 is simpler and holds the lock for less time, so that's what I'll use for buying seats: `UPDATE 1` means sold, `UPDATE 0` means sold out.

### More commands I use

```
docker compose exec db psql -U ticketdrop -d ticketdrop   # open a psql shell
\dt            list tables
\d orders      describe a table (columns, constraints, indexes)
\i /db/x.sql   run a file from inside psql
\timing        show how long each query takes
\x auto        vertical output for wide rows
\q             quit
```

### N + 1 on GET /events
it used to take about 100+ queries to fetch 50 events due to having to fetch venues, tiers, and organizations individually. \
After adding `spring.jpa.properties.hibernate.default_batch_fetch_size=50` it takes about 5 queries, and up to 8 with 100 events.
