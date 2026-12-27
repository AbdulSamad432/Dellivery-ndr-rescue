
-- V4: Create shipment outcomes and TMS operations

CREATE TABLE shipment_outcomes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    conversation_id UUID NOT NULL,

    shipment_id UUID NOT NULL,

    outcome_type VARCHAR(40) NOT NULL,

    outcome_data JSONB NOT NULL DEFAULT '{}'::jsonb,

    customer_confirmed BOOLEAN NOT NULL DEFAULT FALSE,

    status VARCHAR(30) NOT NULL DEFAULT 'PROPOSED',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_outcomes_conversation_shipment
        FOREIGN KEY (conversation_id, shipment_id)
        REFERENCES conversations(id, shipment_id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_outcomes_id_shipment
        UNIQUE (id, shipment_id),

    CONSTRAINT chk_outcomes_type
        CHECK (outcome_type IN (
            'REATTEMPT',
            'ADDRESS_UPDATE',
            'PREPAID',
            'RTO',
            'ESCALATION'
        )),

    CONSTRAINT chk_outcomes_status
        CHECK (status IN (
            'PROPOSED',
            'CONFIRMED',
            'COMPLETED',
            'FAILED'
        )),

    CONSTRAINT chk_outcomes_data_object
        CHECK (jsonb_typeof(outcome_data) = 'object'),

    CONSTRAINT chk_outcomes_completion
        CHECK (
            status <> 'COMPLETED'
            OR customer_confirmed = TRUE
        )
);


CREATE INDEX idx_outcomes_conversation
    ON shipment_outcomes(conversation_id, created_at DESC);


CREATE INDEX idx_outcomes_shipment
    ON shipment_outcomes(shipment_id);


CREATE TABLE tms_operations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    shipment_id UUID NOT NULL,

    conversation_id UUID NOT NULL,

    outcome_id UUID,

    operation_type VARCHAR(40) NOT NULL,

    idempotency_key VARCHAR(150) NOT NULL,

    request_payload JSONB NOT NULL,

    response_payload JSONB,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    attempt_count INTEGER NOT NULL DEFAULT 0,

    last_error TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_tms_operations_shipment
        FOREIGN KEY (brand_id, shipment_id)
        REFERENCES shipments(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_tms_operations_conversation
        FOREIGN KEY (conversation_id, shipment_id)
        REFERENCES conversations(id, shipment_id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_tms_operations_outcome
        FOREIGN KEY (outcome_id, shipment_id)
        REFERENCES shipment_outcomes(id, shipment_id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_tms_operations_idempotency
        UNIQUE (brand_id, idempotency_key),

    CONSTRAINT chk_tms_operations_type
        CHECK (operation_type IN (
            'REATTEMPT',
            'ADDRESS_UPDATE',
            'PREPAID',
            'RTO',
            'OPT_OUT'
        )),

    CONSTRAINT chk_tms_operations_status
        CHECK (status IN (
            'PENDING',
            'IN_PROGRESS',
            'SUCCEEDED',
            'FAILED',
            'UNKNOWN'
        )),

    CONSTRAINT chk_tms_operations_attempts
        CHECK (attempt_count >= 0),

    CONSTRAINT chk_tms_operations_request
        CHECK (jsonb_typeof(request_payload) = 'object'),

    CONSTRAINT chk_tms_operations_response
        CHECK (
            response_payload IS NULL
            OR jsonb_typeof(response_payload) = 'object'
        )
);


CREATE INDEX idx_tms_operations_status
    ON tms_operations(status, updated_at);


CREATE INDEX idx_tms_operations_shipment
    ON tms_operations(shipment_id, created_at DESC);
