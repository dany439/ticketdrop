-- Dev-only fixtures with fixed ids, so the Bruno collection can create events
-- without looking up random seed ids. Generated with AI (test data, not course work).
INSERT INTO organizations (id, name)
VALUES ('00000000-0000-0000-0000-000000000001', 'Bruno Test Org');

INSERT INTO venues (id, name, city, address)
VALUES ('00000000-0000-0000-0000-000000000001', 'Bruno Test Venue', 'Beirut', '1 Test Street');
