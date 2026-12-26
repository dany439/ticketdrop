-- Dev-only fixtures for POST /holds/{id}/confirm: a customer, a published event with one tier
-- per pricing path, and holds with fixed ids for the Bruno collection.
-- Holds can't be created through the API until Module 5. Generated with AI (test data, not course work).
INSERT INTO users (id, email, name)
VALUES ('00000000-0000-0000-0000-000000000001', 'bruno.customer@example.com', 'Bruno Customer');

INSERT INTO events (id, title, status, start_date_time, org_id, venue_id, category)
VALUES ('00000000-0000-0000-0000-000000000400', 'Bruno Order Event', 'PUBLISHED', '2099-06-01 20:00+00',
        '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000001', 'CONCERT');

-- sold counts the seats of the active holds below: seats are reserved when the hold is made.
INSERT INTO ticket_tiers (id, name, event_id, price, capacity, sold, pricing_type, early_bird_price, early_bird_until)
VALUES ('00000000-0000-0000-0000-000000000401', 'Regular', '00000000-0000-0000-0000-000000000400', 50, 100, 3, 'REGULAR', NULL, NULL),
       ('00000000-0000-0000-0000-000000000402', 'Early bird open', '00000000-0000-0000-0000-000000000400', 50, 100, 2, 'EARLY_BIRD', 35, '2099-01-01 00:00+00'),
       ('00000000-0000-0000-0000-000000000403', 'Early bird over', '00000000-0000-0000-0000-000000000400', 50, 100, 2, 'EARLY_BIRD', 35, '2026-01-01 00:00+00'),
       ('00000000-0000-0000-0000-000000000404', 'Promo', '00000000-0000-0000-0000-000000000400', 50, 100, 7, 'PROMO_CODE', NULL, NULL);

INSERT INTO tier_promo_codes (ticket_tier_id, code, discount_type, discount_value)
VALUES ('00000000-0000-0000-0000-000000000404', 'STUDENT', 'PERCENT', 20),
       ('00000000-0000-0000-0000-000000000404', 'FRIENDS', 'FIXED', 15);

INSERT INTO holds (id, no_of_tickets, expiry_date, status, user_id, event_id, ticket_tier_id)
SELECT h.id::uuid, h.seats, h.expiry::timestamptz, 'ACTIVE', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000400', h.tier::uuid
FROM (VALUES ('00000000-0000-0000-0000-000000000411', 2, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000401'),
             ('00000000-0000-0000-0000-000000000412', 2, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000402'),
             ('00000000-0000-0000-0000-000000000413', 2, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000403'),
             ('00000000-0000-0000-0000-000000000414', 2, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000404'),
             ('00000000-0000-0000-0000-000000000415', 2, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000404'),
             ('00000000-0000-0000-0000-000000000416', 2, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000404'),
             ('00000000-0000-0000-0000-000000000417', 1, '2099-01-01 00:00+00', '00000000-0000-0000-0000-000000000404'),
             -- ran out of time, but still says ACTIVE because no job has marked it yet
             ('00000000-0000-0000-0000-000000000418', 1, '2026-01-01 00:00+00', '00000000-0000-0000-0000-000000000401')) AS h(id, seats, expiry, tier);
