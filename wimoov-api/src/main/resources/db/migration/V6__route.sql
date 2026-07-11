-- =========================================================================
-- route feature (itineraires/directions d'une ligne de bus)
-- =========================================================================
CREATE TABLE route (
    id                   UUID PRIMARY KEY,
    line_id              UUID NOT NULL,
    direction            VARCHAR(255) NOT NULL,
    origin_stop_id       UUID NOT NULL,
    destination_stop_id  UUID NOT NULL,
    created_date         TIMESTAMPTZ NOT NULL,
    last_modified_date   TIMESTAMPTZ NOT NULL,
    version              BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_route_line_direction UNIQUE (line_id, direction),
    CONSTRAINT fk_route_line FOREIGN KEY (line_id) REFERENCES line (id) ON DELETE RESTRICT,
    CONSTRAINT fk_route_origin_stop FOREIGN KEY (origin_stop_id) REFERENCES stop (id) ON DELETE RESTRICT,
    CONSTRAINT fk_route_destination_stop FOREIGN KEY (destination_stop_id) REFERENCES stop (id) ON DELETE RESTRICT
);

-- No surrogate id: an ordered child collection of Route, fully owned by its parent
-- (JPA @ElementCollection + @OrderColumn managing "sequence"); rows are replaced
-- wholesale on each write, never updated individually.
CREATE TABLE route_stop (
    route_id                       UUID NOT NULL,
    sequence                       INT NOT NULL,
    stop_id                        UUID NOT NULL,
    time_from_previous_seconds     INT,
    distance_from_previous_meters  DOUBLE PRECISION,
    CONSTRAINT pk_route_stop PRIMARY KEY (route_id, sequence),
    CONSTRAINT fk_route_stop_route FOREIGN KEY (route_id) REFERENCES route (id) ON DELETE CASCADE,
    CONSTRAINT fk_route_stop_stop FOREIGN KEY (stop_id) REFERENCES stop (id) ON DELETE RESTRICT
);

CREATE INDEX idx_route_line_id ON route (line_id);
CREATE INDEX idx_route_stop_stop_id ON route_stop (stop_id);
