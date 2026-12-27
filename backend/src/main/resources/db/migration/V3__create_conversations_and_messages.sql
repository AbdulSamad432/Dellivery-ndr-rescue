
-- V3: Create conversations and messages

CREATE TABLE conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    shipment_id UUID NOT NULL,

    ndr_event_id UUID NOT NULL UNIQUE,

    config_id UUID NOT NULL,

    status VARCHAR(40) NOT NULL DEFAULT 'INITIATED',

    language VARCHAR(20),

    channel VARCHAR(30) NOT NULL DEFAULT 'WEB_CHAT',

    started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    last_message_at TIMESTAMPTZ,

    reminder_sent_at TIMESTAMPTZ,

    closed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_conversations_shipment
        FOREIGN KEY (brand_id, shipment_id)
        REFERENCES shipments(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_conversations_ndr
        FOREIGN KEY (brand_id, ndr_event_id)
        REFERENCES ndr_events(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_conversations_config
        FOREIGN KEY (brand_id, config_id)
        REFERENCES brand_configs(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_conversations_id_shipment
        UNIQUE (id, shipment_id),

    CONSTRAINT uq_conversations_brand_id
        UNIQUE (brand_id, id),

    CONSTRAINT chk_conversations_status
        CHECK (status IN (
            'INITIATED',
            'AWAITING_CUSTOMER',
            'COLLECTING_INFORMATION',
            'AWAITING_CONFIRMATION',
            'PROCESSING_ACTION',
            'RESOLVED',
            'ESCALATED',
            'CLOSED_REFUSED',
            'CLOSED_ABUSIVE',
            'OPTED_OUT',
            'EXPIRED'
        )),

    CONSTRAINT chk_conversations_channel
        CHECK (channel IN ('WEB_CHAT', 'WHATSAPP', 'TELEGRAM')),

    CONSTRAINT chk_conversations_closed_at
        CHECK (
            status NOT IN (
                'RESOLVED',
                'CLOSED_REFUSED',
                'CLOSED_ABUSIVE',
                'OPTED_OUT',
                'EXPIRED'
            )
            OR closed_at IS NOT NULL
        )
);


CREATE INDEX idx_conversations_brand_status
    ON conversations(brand_id, status, updated_at DESC);


CREATE INDEX idx_conversations_shipment
    ON conversations(shipment_id);


CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    conversation_id UUID NOT NULL,

    direction VARCHAR(10) NOT NULL,

    sender_type VARCHAR(20) NOT NULL,

    message_text TEXT NOT NULL,

    detected_intent VARCHAR(60),

    language VARCHAR(20),

    delivery_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    external_message_id VARCHAR(150),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_messages_conversation
        FOREIGN KEY (conversation_id)
        REFERENCES conversations(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_messages_direction
        CHECK (direction IN ('INBOUND', 'OUTBOUND')),

    CONSTRAINT chk_messages_sender
        CHECK (sender_type IN ('CUSTOMER', 'AGENT', 'SYSTEM', 'OPERATOR')),

    CONSTRAINT chk_messages_delivery_status
        CHECK (delivery_status IN (
            'PENDING',
            'SENT',
            'DELIVERED',
            'FAILED',
            'RECEIVED'
        )),

    CONSTRAINT chk_messages_external_id
        CHECK (
            external_message_id IS NULL
            OR length(trim(external_message_id)) > 0
        )
);


CREATE INDEX idx_messages_conversation_created
    ON messages(conversation_id, created_at ASC);


CREATE UNIQUE INDEX uq_messages_external_id
    ON messages(conversation_id, external_message_id)
    WHERE external_message_id IS NOT NULL;
