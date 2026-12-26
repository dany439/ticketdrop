-- Module 4: Money (amount + currency), per-tier pricing, and holds/orders that reference
-- their aggregates by id. Written by AI (schema plumbing for the course's Module 4 build steps).

-- 1. Money: every stored amount gets an ISO 4217 currency code next to it.
--    text + CHECK instead of char(3): Hibernate's ddl-auto=validate accepts text for a String/Currency field.
ALTER TABLE ticket_tiers
    ADD COLUMN currency text NOT NULL DEFAULT 'USD'
        CONSTRAINT ticket_tiers_currency_format CHECK (currency ~ '^[A-Z]{3}$');

ALTER TABLE order_items
    ADD COLUMN currency text NOT NULL DEFAULT 'USD'
        CONSTRAINT order_items_currency_format CHECK (currency ~ '^[A-Z]{3}$');

-- 2. Pricing strategy per tier (step 8): REGULAR, EARLY_BIRD (cheaper until a date) or PROMO_CODE.
ALTER TABLE ticket_tiers
    ADD COLUMN pricing_type text NOT NULL DEFAULT 'REGULAR'
        CONSTRAINT ticket_tiers_pricing_type_not_allowed CHECK (pricing_type IN ('REGULAR', 'EARLY_BIRD', 'PROMO_CODE')),
    ADD COLUMN early_bird_price numeric(10,2),
    ADD COLUMN early_bird_until timestamptz,
    ADD CONSTRAINT ticket_tiers_early_bird_complete CHECK (
        pricing_type <> 'EARLY_BIRD'
        OR (early_bird_price > 0 AND early_bird_price < price AND early_bird_until IS NOT NULL));

-- Promo codes are value objects of a tier (no id of their own): the key is (tier, code).
-- Codes are stored upper-case so 'save10' and 'SAVE10' can't both exist.
CREATE TABLE tier_promo_codes (
    ticket_tier_id uuid NOT NULL,
    code text NOT NULL,
    discount_type text NOT NULL,
    discount_value numeric(10,2) NOT NULL,
    PRIMARY KEY (ticket_tier_id, code),
    CONSTRAINT tier_promo_codes_fk_ticket_tier FOREIGN KEY (ticket_tier_id) REFERENCES ticket_tiers ON DELETE CASCADE,
    CONSTRAINT tier_promo_codes_code_upper CHECK (code = upper(code) AND code <> ''),
    CONSTRAINT tier_promo_codes_type_not_allowed CHECK (discount_type IN ('PERCENT', 'FIXED')),
    CONSTRAINT tier_promo_codes_positive_value CHECK (discount_value > 0),
    CONSTRAINT tier_promo_codes_percent_below_100 CHECK (discount_type <> 'PERCENT' OR discount_value < 100)
);

-- 3. Holds reference their event by id (the use case loads the Event aggregate from it),
--    and the 'ORDER' status becomes 'CONVERTED' (HoldStatus.ORDER reads badly next to the Order class).
ALTER TABLE holds ADD COLUMN event_id uuid;

UPDATE holds h
SET event_id = t.event_id
FROM ticket_tiers t
WHERE t.id = h.ticket_tier_id;

ALTER TABLE holds
    ALTER COLUMN event_id SET NOT NULL,
    ADD CONSTRAINT holds_fk_event FOREIGN KEY (event_id) REFERENCES events,
    DROP CONSTRAINT holds_status_not_allowed;

UPDATE holds SET status = 'CONVERTED' WHERE status = 'ORDER';

ALTER TABLE holds
    ADD CONSTRAINT holds_status_not_allowed CHECK (status IN ('ACTIVE', 'EXPIRED', 'CONVERTED'));

-- 4. Orders: which event (by id), which hold they came from (at most one order per hold),
--    and the total as Money (amount + currency).
ALTER TABLE orders
    ADD COLUMN event_id uuid,
    ADD COLUMN hold_id uuid,
    ADD COLUMN currency text NOT NULL DEFAULT 'USD'
        CONSTRAINT orders_currency_format CHECK (currency ~ '^[A-Z]{3}$'),
    ADD COLUMN total_amount numeric(12,2);

-- Backfill existing (seed) orders from their items. Every existing order has at least one item.
UPDATE orders o
SET event_id = x.event_id,
    total_amount = x.total
FROM (SELECT oi.order_id,
             min(t.event_id::text)::uuid AS event_id,
             sum(oi.quantity * oi.price_per_seat) AS total
      FROM order_items oi
      JOIN ticket_tiers t ON t.id = oi.ticket_tier_id
      GROUP BY oi.order_id) AS x
WHERE x.order_id = o.id;

ALTER TABLE orders
    ALTER COLUMN event_id SET NOT NULL,
    ALTER COLUMN total_amount SET NOT NULL,
    ADD CONSTRAINT orders_fk_event FOREIGN KEY (event_id) REFERENCES events,
    ADD CONSTRAINT orders_fk_hold FOREIGN KEY (hold_id) REFERENCES holds,
    ADD CONSTRAINT orders_hold_id_unique UNIQUE (hold_id),
    ADD CONSTRAINT orders_non_negative_total CHECK (total_amount >= 0);

CREATE INDEX orders_event_id_idx ON orders (event_id);
