-- DROP TABLE IF EXISTS tickets;
-- DROP TABLE IF EXISTS order_items;
-- DROP TABLE IF EXISTS orders;
-- DROP TABLE IF EXISTS holds;
-- DROP TABLE IF EXISTS ticket_tiers;
-- DROP TABLE IF EXISTS events;
-- DROP TABLE IF EXISTS venues;
-- DROP TABLE IF EXISTS users;
-- DROP TABLE IF EXISTS organizations;


CREATE TABLE organizations (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL UNIQUE
);

CREATE TABLE users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    email text NOT NULL UNIQUE,
    name text NOT NULL,
    role text NOT NULL DEFAULT 'CUSTOMER',
    org_id uuid REFERENCES organizations ON DELETE CASCADE,
    CONSTRAINT users_role_not_allowed CHECK ( role IN ('CUSTOMER', 'STAFF') ),
    CONSTRAINT users_staff_org_fk CHECK(ROLE <> 'STAFF' OR org_id IS NOT NULL)
);

CREATE TABLE venues (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL,
    city text NOT NULL,
    address text NOT NULL,
    UNIQUE (city, name)
);

CREATE TABLE events (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    title text NOT NULL,
    status text NOT NULL DEFAULT 'DRAFT' ,
    start_date_time TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    org_id uuid NOT NULL,
    venue_id uuid NOT NULL,
    CONSTRAINT events_fk_venues FOREIGN KEY (venue_id) REFERENCES venues,
    CONSTRAINT events_fk_org FOREIGN KEY (org_id) REFERENCES organizations,
    CONSTRAINT event_status_not_allowed CHECK (status IN ('DRAFT', 'PUBLISHED', 'CANCELLED', 'SALES_CLOSED'))
);

CREATE TABLE ticket_tiers (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL,
    event_id uuid NOT NULL,
    price numeric(10,2) NOT NULL,
    capacity int NOT NULL,
    sold int NOT NULL DEFAULT 0,
    CONSTRAINT ticket_tiers_fk_events FOREIGN KEY (event_id) REFERENCES events,
    CONSTRAINT ticket_tiers_positive_price CHECK (price > 0),
    CONSTRAINT ticket_tiers_positive_capacity CHECK (capacity > 0),
    CONSTRAINT ticket_tiers_positive_sold CHECK (sold >= 0),
    CONSTRAINT ticket_tiers_sold_less_than_capacity CHECK (sold <= capacity),
    UNIQUE(event_id, name)
);

CREATE TABLE holds (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    no_of_tickets int NOT NULL,
    expiry_date timestamptz NOT NULL,
    status text NOT NULL DEFAULT 'ACTIVE',
    user_id uuid NOT NULL,
    ticket_tier_id uuid NOT NULL,
    CONSTRAINT holds_status_not_allowed CHECK (status IN ('ACTIVE', 'EXPIRED', 'ORDER')),
    CONSTRAINT holds_positive_no_of_tickets CHECK (no_of_tickets > 0),
    CONSTRAINT holds_fk_user FOREIGN KEY (user_id) REFERENCES users ON DELETE CASCADE,
    CONSTRAINT holds_fk_ticket_tier FOREIGN KEY (ticket_tier_id) REFERENCES ticket_tiers
);

CREATE TABLE orders (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid,
    order_date timestamptz NOT NULL DEFAULT now(),
    status text NOT NULL DEFAULT 'CONFIRMED',
    CONSTRAINT orders_status_not_allowed CHECK (status IN ('CONFIRMED', 'CANCELLED', 'REFUNDED')),
    CONSTRAINT orders_fk_user FOREIGN KEY (user_id) REFERENCES users ON DELETE SET NULL
);

CREATE TABLE order_items (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    ticket_tier_id uuid NOT NULL,
    order_id uuid NOT NULL,
    quantity int NOT NULL,
    price_per_seat numeric(10,2) NOT NULL,
    CONSTRAINT order_items_positive_quantity CHECK (quantity > 0),
    CONSTRAINT order_items_positive_price_per_seat CHECK (price_per_seat > 0),
    CONSTRAINT order_items_fk_ticket_tier_id FOREIGN KEY (ticket_tier_id) REFERENCES ticket_tiers,
    CONSTRAINT order_items_fk_order FOREIGN KEY (order_id) REFERENCES orders
);

CREATE TABLE tickets (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code text NOT NULL UNIQUE,
    status text NOT NULL DEFAULT 'VALID',
    issued_at timestamptz NOT NULL DEFAULT now(),
    order_item_id uuid NOT NULL,
    CONSTRAINT tickets_fk_order_items FOREIGN KEY (order_item_id) REFERENCES order_items,
    CONSTRAINT tickets_status_not_allowed CHECK (status IN ('VALID', 'USED', 'REFUNDED'))
);

CREATE INDEX orders_user_id_order_date_idx ON orders (user_id, order_date DESC);