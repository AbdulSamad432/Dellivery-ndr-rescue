
-- V6: Create outbox events and supporting indexes

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    conversation_id UUID,

    event_type VARCHAR(50) NOT NULL,

    deduplication_key VARCHAR(150),

    payload JSONB NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    attempt_count INTEGER NOT NULL DEFAULT 0,

    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    locked_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    completed_at TIMESTAMPTZ,

    CONSTRAINT fk_outbox_brand
        FOREIGN KEY (brand_id)
        REFERENCES brands(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_outbox_conversation
        FOREIGN KEY (brand_id, conversation_id)
        REFERENCES conversations(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_outbox_deduplication
        UNIQUE (brand_id, deduplication_key),

    CONSTRAINT chk_outbox_event_type
        CHECK (length(trim(event_type)) > 0),

    CONSTRAINT chk_outbox_status
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'COMPLETED',
            'FAILED',
            'CANCELLED'
        )),

    CONSTRAINT chk_outbox_attempt_count
        CHECK (attempt_count >= 0),

    CONSTRAINT chk_outbox_payload
        CHECK (jsonb_typeof(payload) = 'object'),

    CONSTRAINT chk_outbox_completion
        CHECK (
            (status = 'COMPLETED' AND completed_at IS NOT NULL)
            OR
            (status <> 'COMPLETED' AND completed_at IS NULL)
        )
);


CREATE INDEX idx_outbox_pending
    ON outbox_events(next_attempt_at, created_at)
    WHERE status = 'PENDING';


CREATE INDEX idx_outbox_processing
    ON outbox_events(locked_at)
    WHERE status = 'PROCESSING';


CREATE INDEX idx_outbox_conversation
    ON outbox_events(conversation_id, created_at DESC)
    WHERE conversation_id IS NOT NULL;


-- Additional operational indexes

CREATE INDEX idx_shipments_brand_updated
    ON shipments(brand_id, updated_at DESC);


CREATE INDEX idx_ndr_events_reason
    ON ndr_events(brand_id, reason_code);


CREATE INDEX idx_conversations_last_message
    ON conversations(last_message_at DESC)
    WHERE last_message_at IS NOT NULL;
