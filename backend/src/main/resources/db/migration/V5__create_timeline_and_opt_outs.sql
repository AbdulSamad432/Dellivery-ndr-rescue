
-- V5: Create timeline events and customer opt-outs

CREATE TABLE timeline_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    shipment_id UUID NOT NULL,

    event_type VARCHAR(50) NOT NULL,

    description TEXT NOT NULL,

    metadata JSONB,

    source VARCHAR(30) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_timeline_events_shipment
        FOREIGN KEY (brand_id, shipment_id)
        REFERENCES shipments(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_timeline_event_type
        CHECK (length(trim(event_type)) > 0),

    CONSTRAINT chk_timeline_source
        CHECK (source IN (
            'TMS',
            'AGENT',
            'CUSTOMER',
            'OPERATOR',
            'SYSTEM'
        )),

    CONSTRAINT chk_timeline_metadata
        CHECK (
            metadata IS NULL
            OR jsonb_typeof(metadata) = 'object'
        )
);


CREATE INDEX idx_timeline_shipment_created
    ON timeline_events(shipment_id, created_at ASC);


CREATE INDEX idx_timeline_brand_event
    ON timeline_events(brand_id, event_type, created_at DESC);


CREATE TABLE customer_opt_outs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    customer_phone_hash VARCHAR(128) NOT NULL,

    reason VARCHAR(40) NOT NULL DEFAULT 'STOP',

    opted_out_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_customer_opt_outs_brand
        FOREIGN KEY (brand_id)
        REFERENCES brands(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_customer_opt_out_brand_phone
        UNIQUE (brand_id, customer_phone_hash),

    CONSTRAINT chk_customer_opt_out_reason
        CHECK (reason IN ('STOP', 'MANUAL', 'OTHER')),

    CONSTRAINT chk_customer_opt_out_hash
        CHECK (length(trim(customer_phone_hash)) > 0)
);


CREATE INDEX idx_customer_opt_out_brand
    ON customer_opt_outs(brand_id, opted_out_at DESC);
