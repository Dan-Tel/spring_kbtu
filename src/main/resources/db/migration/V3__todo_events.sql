CREATE TABLE todo_outbox (
    event_id UUID PRIMARY KEY,
    todo_id BIGINT NOT NULL REFERENCES todo(id),
    title VARCHAR(64) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ
);

CREATE INDEX todo_outbox_pending_idx
    ON todo_outbox(occurred_at)
    WHERE published_at IS NULL;

CREATE TABLE processed_events (
    event_id UUID PRIMARY KEY,
    handled_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE todo_event_audit (
    event_id UUID PRIMARY KEY REFERENCES processed_events(event_id),
    todo_id BIGINT NOT NULL,
    title VARCHAR(64) NOT NULL,
    handled_at TIMESTAMPTZ NOT NULL DEFAULT now()
);