ALTER TABLE events
    ADD COLUMN category text NOT NULL DEFAULT 'OTHER'
    CONSTRAINT events_category_not_allowed CHECK (category IN ('CONCERT', 'SPORTS', 'THEATRE', 'CONFERENCE', 'OTHER'));