CREATE SCHEMA IF NOT EXISTS recording_management;

CREATE SEQUENCE recording_management.recording_session_sequence
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE recording_management.recording_session
(
    id         BIGINT                   NOT NULL DEFAULT nextval('recording_management.recording_session_sequence'),
    event_type VARCHAR(255),
    device_id  VARCHAR(255),
    is_session_active BOOLEAN,
    call_id    VARCHAR(255),
    start_time TIMESTAMP WITH TIME ZONE,
    end_time   TIMESTAMP WITH TIME ZONE,
    CONSTRAINT recording_session_pkey PRIMARY KEY (id)
);

ALTER SEQUENCE recording_management.recording_session_sequence
    OWNED BY recording_management.recording_session.id;

CREATE INDEX recording_session_device_id_idx
    ON recording_management.recording_session (device_id);
