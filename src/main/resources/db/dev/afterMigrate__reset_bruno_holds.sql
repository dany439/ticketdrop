-- Dev only. Flyway runs this file on every app start (an afterMigrate callback, not a migration).
-- A hold can be confirmed once, so this makes the fixture holds from V3_1 usable again:
-- restart the app before running the Bruno order requests a second time.
DELETE FROM order_items
WHERE order_id IN (SELECT id FROM orders WHERE event_id = '00000000-0000-0000-0000-000000000400');

DELETE FROM orders
WHERE event_id = '00000000-0000-0000-0000-000000000400';

UPDATE holds SET status = 'ACTIVE'
WHERE event_id = '00000000-0000-0000-0000-000000000400';
