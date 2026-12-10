-- TicketDrop seed data: about 200 events and 200,000 tickets.
-- Generated with AI (Module 2 deviation: seed only). Rerunnable: wipes every table first.
-- Run after schema.sql:  psql ... -v ON_ERROR_STOP=1 -f /db/seed.sql

BEGIN;

TRUNCATE tickets, order_items, orders, holds, ticket_tiers, events, venues, users, organizations CASCADE;

SELECT setseed(0.42);  -- steadier numbers between runs (uuids still differ)

-- 20 organizations
INSERT INTO organizations (name)
SELECT 'Organization ' || g
FROM generate_series(1, 20) AS g;

-- 50 venues across 5 cities
INSERT INTO venues (name, city, address)
SELECT 'Venue ' || g,
       (ARRAY['Beirut', 'Tripoli', 'Byblos', 'Sidon', 'Zahle'])[(g % 5) + 1],
       g || ' Main Street'
FROM generate_series(1, 50) AS g;

-- 3 staff per organization (60), then 5,000 customers with no organization
INSERT INTO users (email, name, role, org_id)
SELECT 'staff' || o.n || '_' || s || '@ticketdrop.test',
       'Staff ' || o.n || '-' || s,
       'STAFF',
       o.id
FROM (SELECT id, row_number() OVER (ORDER BY name) AS n FROM organizations) AS o
CROSS JOIN generate_series(1, 3) AS s;

INSERT INTO users (email, name, role)
SELECT 'customer' || g || '@ticketdrop.test', 'Customer ' || g, 'CUSTOMER'
FROM generate_series(1, 5000) AS g;

-- 200 events. Dates run from 60 days ago to 90 days ahead.
-- Every 15th event (g % 15 = 7) is a "no sales" event a few days ahead.
-- Every 20th is DRAFT, every 25th is CANCELED, the rest PUBLISHED.
WITH o AS (SELECT id, row_number() OVER (ORDER BY name) AS n FROM organizations),
     v AS (SELECT id, row_number() OVER (ORDER BY name) AS n FROM venues)
INSERT INTO events (title, status, start_date_time, created_at, org_id, venue_id)
SELECT 'Event ' || g,
       CASE WHEN g % 25 = 0 THEN 'CANCELED'
            WHEN g % 20 = 1 THEN 'DRAFT'
            ELSE 'PUBLISHED' END,
       CASE WHEN g % 15 = 7 THEN date_trunc('hour', now()) + (3 + g % 25) * interval '1 day' + interval '20 hours'
            ELSE date_trunc('day', now()) + ((g * 37) % 150 - 60) * interval '1 day' + interval '20 hours' END,
       now() - interval '120 days',
       o.id,
       v.id
FROM generate_series(1, 200) AS g
JOIN o ON o.n = (g % 20) + 1
JOIN v ON v.n = (g % 50) + 1;

-- 2 to 4 tiers per event. Capacity is a placeholder until sold is known (fixed at the end).
INSERT INTO ticket_tiers (name, event_id, price, capacity, sold)
SELECT (ARRAY['General', 'VIP', 'Balcony', 'Early Bird'])[t],
       e.id,
       (ARRAY[30.00, 120.00, 55.00, 20.00])[t] + (e.n % 5) * 5,
       1000000,
       0
FROM (SELECT id, row_number() OVER (ORDER BY title) AS n FROM events) AS e
CROSS JOIN LATERAL generate_series(1, 2 + (e.n % 3)::int) AS t;

-- 80,000 planned orders, each with one order item of 1 to 4 seats on a random sellable tier.
-- Sellable = PUBLISHED or CANCELED event that isn't one of the "no sales" events.
CREATE TEMP TABLE sellable_tiers AS
SELECT t.id AS tier_id, t.price, e.start_date_time, e.status AS event_status,
       row_number() OVER (ORDER BY t.id) AS n
FROM ticket_tiers t
JOIN events e ON e.id = t.event_id
WHERE e.status IN ('PUBLISHED', 'CANCELED')
  AND split_part(e.title, ' ', 2)::int % 15 <> 7;

CREATE TEMP TABLE planned_orders AS
SELECT gen_random_uuid() AS order_id,
       st.tier_id,
       st.price,
       c.id AS user_id,
       1 + floor(random() * 4)::int AS quantity,
       least(now(), st.start_date_time) - random() * interval '40 days' - interval '1 hour' AS order_date,
       CASE WHEN st.event_status = 'CANCELED' THEN 'CANCELED'
            WHEN random() < 0.03 THEN 'REFUNDED'
            ELSE 'CONFIRMED' END AS status,
       st.start_date_time
FROM (SELECT g,
             1 + floor(random() * (SELECT count(*) FROM sellable_tiers))::int AS tier_n,
             1 + floor(random() * 5000)::int AS customer_n
      FROM generate_series(1, 80000) AS g) AS p
JOIN sellable_tiers st ON st.n = p.tier_n
JOIN (SELECT id, row_number() OVER (ORDER BY email) AS n FROM users WHERE role = 'CUSTOMER') AS c
  ON c.n = p.customer_n;

INSERT INTO orders (id, user_id, order_date, status)
SELECT order_id, user_id, order_date, status FROM planned_orders;

INSERT INTO order_items (ticket_tier_id, order_id, quantity, price_per_seat)
SELECT tier_id, order_id, quantity, price FROM planned_orders;

-- One ticket per seat
INSERT INTO tickets (code, status, issued_at, order_item_id)
SELECT gen_random_uuid()::text,
       CASE WHEN po.status <> 'CONFIRMED' THEN 'REFUNDED'
            WHEN po.start_date_time < now() THEN 'USED'
            ELSE 'VALID' END,
       po.order_date,
       oi.id
FROM order_items oi
JOIN planned_orders po ON po.order_id = oi.order_id
CROSS JOIN LATERAL generate_series(1, oi.quantity) AS seat;

-- sold = seats still taken (refunded/cancelled seats are back on sale).
-- Capacity is set around it: every 12th event is nearly sold out (under 10% left),
-- the rest have 20-60% headroom, and tiers with no sales get 100-500 seats.
UPDATE ticket_tiers tt
SET sold = s.sold,
    capacity = CASE
        WHEN s.sold = 0 THEN 100 + floor(random() * 400)::int
        WHEN s.event_n % 12 = 0 THEN s.sold + greatest(1, floor(s.sold * 0.05)::int)
        ELSE ceil(s.sold * (1.2 + random() * 0.4))::int END
FROM (SELECT t.id,
             split_part(e.title, ' ', 2)::int AS event_n,
             count(k.id) FILTER (WHERE k.status <> 'REFUNDED')::int AS sold
      FROM ticket_tiers t
      JOIN events e ON e.id = t.event_id
      LEFT JOIN order_items oi ON oi.ticket_tier_id = t.id
      LEFT JOIN tickets k ON k.order_item_id = oi.id
      GROUP BY t.id, e.title) AS s
WHERE tt.id = s.id;

-- 300 holds on future published events: half still active, half expired
INSERT INTO holds (no_of_tickets, expiry_date, status, user_id, ticket_tier_id)
SELECT 1 + floor(random() * 4)::int,
       CASE WHEN g % 2 = 0 THEN now() + interval '10 minutes' - random() * interval '9 minutes'
            ELSE now() - random() * interval '5 days' END,
       CASE WHEN g % 2 = 0 THEN 'ACTIVE' ELSE 'EXPIRED' END,
       c.id,
       ft.id
FROM generate_series(1, 300) AS g
JOIN (SELECT id, row_number() OVER (ORDER BY email) AS n FROM users WHERE role = 'CUSTOMER') AS c
  ON c.n = (g * 13) % 5000 + 1
JOIN (SELECT t.id, row_number() OVER (ORDER BY t.id) AS n,
             count(*) OVER () AS total
      FROM ticket_tiers t JOIN events e ON e.id = t.event_id
      WHERE e.status = 'PUBLISHED' AND e.start_date_time > now()) AS ft
  ON ft.n = g % ft.total + 1;

DROP TABLE sellable_tiers, planned_orders;

COMMIT;

ANALYZE;

-- Quick check: row counts, and sold must equal the non-refunded tickets
SELECT (SELECT count(*) FROM events)       AS events,
       (SELECT count(*) FROM ticket_tiers) AS tiers,
       (SELECT count(*) FROM orders)       AS orders,
       (SELECT count(*) FROM tickets)      AS tickets,
       (SELECT sum(sold) FROM ticket_tiers) AS sold,
       (SELECT count(*) FROM tickets WHERE status <> 'REFUNDED') AS seats_taken;
