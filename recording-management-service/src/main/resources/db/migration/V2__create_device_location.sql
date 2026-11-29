CREATE EXTENSION IF NOT EXISTS postgis;

CREATE SEQUENCE recording_management.device_location_sequence
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE recording_management.device_location
(
    id          BIGINT                   NOT NULL DEFAULT nextval('recording_management.device_location_sequence'),
    location    geometry(Point, 4326)    NOT NULL,
    device_id   VARCHAR(255)             NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT device_location_pkey PRIMARY KEY (id),
    CONSTRAINT device_location_coordinates_check CHECK (
        ST_Y(location) BETWEEN -90 AND 90 AND ST_X(location) BETWEEN -180 AND 180
    )
);

ALTER SEQUENCE recording_management.device_location_sequence
    OWNED BY recording_management.device_location.id;

CREATE INDEX device_location_device_id_idx
    ON recording_management.device_location (device_id);
