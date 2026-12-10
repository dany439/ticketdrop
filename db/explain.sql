-- Scratch file for Step 6: EXPLAIN ANALYZE on every report query.
-- Not part of the deliverable; don't commit it.
-- Run: docker compose exec db psql -U ticketdrop -d ticketdrop -f /db/explain.sql

\timing off

\echo '===== Query 1 ====='
EXPLAIN ANALYZE
SELECT e.title, SUM(o.quantity * o.price_per_seat)
       FROM events AS e join ticket_tiers AS t ON e.id = t.event_id
       JOIN order_items AS o ON o.ticket_tier_id = t.id
       JOIN orders ON orders.id = o.order_id AND orders.status='CONFIRMED'
    GROUP BY e.title
    ORDER BY 2 DESC;

\echo '===== Query 2 ====='
EXPLAIN ANALYZE
SELECT o.name, SUM(ot.quantity)
    FROM organizations o JOIN events e ON o.id = e.org_id
        JOIN ticket_tiers t on e.id = t.event_id
        JOIN order_items ot on ot.ticket_tier_id = t.id
                JOIN orders ord ON ord.id = ot.order_id
    WHERE ord.order_date >= now() - interval '30 days' AND ord.status = 'CONFIRMED'
    GROUP BY o.name
    ORDER BY SUM(ot.quantity) DESC
    LIMIT 5;

\echo '===== Query 3 ====='
EXPLAIN ANALYZE
SELECT e.title
    FROM events e JOIN ticket_tiers t ON e.id = t.event_id
    GROUP BY e.title
    HAVING (SUM((capacity - sold)) * 100.0 / SUM(t.capacity) < 10.0)
    ORDER BY SUM((capacity - sold)) * 100.0 / SUM(t.capacity) ASC;

\echo '===== Query 4 ====='
EXPLAIN ANALYZE
SELECT u.name, u.email, COUNT(DISTINCT t.event_id)
    FROM users u JOIN orders o ON u.id = o.user_id
        JOIN order_items ot ON o.id = ot.order_id
        JOIN ticket_tiers t ON t.id = ot.ticket_tier_id
    GROUP BY u.id
    HAVING (COUNT(DISTINCT t.event_id) >= 3);

\echo '===== Query 5 ====='
EXPLAIN ANALYZE
WITH daily AS (SELECT tt.issued_at::date AS day, count(*) AS issued
               FROM events AS e JOIN ticket_tiers AS t ON e.id = t.event_id AND e.title = 'Event 3'
                                JOIN order_items AS o ON o.ticket_tier_id = t.id
                                JOIN tickets tt ON tt.order_item_id = o.id AND (tt.status = 'VALID' OR tt.status = 'USED')
                                    GROUP BY tt.issued_at::date
               )
SELECT day, issued, sum(issued) OVER (ORDER BY day) AS running_total FROM daily ORDER BY day;

\echo '===== Query 6 ====='
EXPLAIN ANALYZE
SELECT e.title, t.name, t.sold, t.capacity, round(sold*100.0/capacity, 1)
    FROM events e JOIN ticket_tiers t ON e.id = t.event_id;

\echo '===== Query 7 ====='
EXPLAIN ANALYZE
SELECT e.title, e.start_date_time
    FROM events AS e JOIN ticket_tiers AS t ON e.id = t.event_id
        LEFT JOIN
            (SELECT ot.ticket_tier_id, ot.quantity FROM order_items ot
                JOIN orders o ON o.id = ot.order_id WHERE o.status = 'CONFIRMED') AS s ON t.id = s.ticket_tier_id
    WHERE e.start_date_time >= date_trunc('day', now()) + interval '1 day'
        AND e.start_date_time < date_trunc('day', now()) + interval '7 days'
        AND e.status = 'PUBLISHED'
    GROUP BY e.id, e.title
    HAVING COUNT(s.quantity) = 0;

\echo '===== Query 8 ====='
EXPLAIN ANALYZE
SELECT  u.name, o.id order_id, o.order_date
    FROM users u CROSS JOIN LATERAL (
        SELECT id, order_date
            FROM orders o
            WHERE u.id = user_id
            ORDER BY order_date DESC
            LIMIT 1
        ) AS o;