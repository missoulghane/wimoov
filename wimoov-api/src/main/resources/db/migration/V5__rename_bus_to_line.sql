-- =========================================================================
-- Rename the "bus" concept to "line": it represents a referential bus line
-- (number, type, status, description), not a physical vehicle.
-- =========================================================================
ALTER TABLE bus RENAME TO line;
ALTER TABLE line RENAME CONSTRAINT uk_bus_number TO uk_line_number;

ALTER TABLE stop_served_line RENAME COLUMN bus_id TO line_id;
ALTER TABLE stop_served_line RENAME CONSTRAINT fk_stop_served_line_bus TO fk_stop_served_line_line;
