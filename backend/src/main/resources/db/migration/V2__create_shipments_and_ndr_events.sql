
-- V2: Create shipments and NDR events

CREATE TABLE shipments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    awb VARCHAR(80) NOT NULL,

    customer_name VARCHAR(150),

    customer_phone_encrypted TEXT,

    customer_phone_hash VARCHAR(128),

    preferred_language VARCHAR(20),

    payment_mode VARCHAR(30),

    cod_amount NUMERIC(10, 2),

    address_line1 TEXT,

    landmark TEXT,

    city VARCHAR(100),

    pincode VARCHAR(10),

    tms_status VARCHAR(40),

    tms_opted_out BOOLEAN NOT NULL DEFAULT FALSE,

    last_synced_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shipments_brand
        FOREIGN KEY (brand_id)
        REFERENCES brands(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_shipments_brand_awb
        UNIQUE (brand_id, awb),

    -- Supports composite foreign keys that enforce brand consistency.
    CONSTRAINT uq_shipments_brand_id
        UNIQUE (brand_id, id),

    CONSTRAINT chk_shipments_awb_not_blank
        CHECK (length(trim(awb)) > 0),

    CONSTRAINT chk_shipments_cod_amount
        CHECK (cod_amount IS NULL OR cod_amount >= 0)
);


CREATE INDEX idx_shipments_brand_status
    ON shipments(brand_id, tms_status);


CREATE INDEX idx_shipments_awb
    ON shipments(awb);


CREATE TABLE ndr_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    shipment_id UUID NOT NULL,

    tms_ndr_id VARCHAR(100) NOT NULL,

    reason_code VARCHAR(60) NOT NULL,

    courier_remark TEXT,

    attempt_no INTEGER NOT NULL,

    attempted_at TIMESTAMPTZ,

    source VARCHAR(20) NOT NULL,

    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ndr_events_shipment
        FOREIGN KEY (brand_id, shipment_id)
        REFERENCES shipments(brand_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_ndr_events_tms_id
        UNIQUE (brand_id, tms_ndr_id),

    CONSTRAINT uq_ndr_events_brand_id
        UNIQUE (brand_id, id),

    CONSTRAINT chk_ndr_events_attempt_no
        CHECK (attempt_no > 0),

    CONSTRAINT chk_ndr_events_source
        CHECK (source IN ('POLLING', 'WEBHOOK')),

    CONSTRAINT chk_ndr_events_reason
        CHECK (length(trim(reason_code)) > 0)
);


CREATE INDEX idx_ndr_events_shipment_attempted
    ON ndr_events(shipment_id, attempted_at DESC);


CREATE INDEX idx_ndr_events_brand_received
    ON ndr_events(brand_id, received_at DESC);
