# Database Design — Dellivery NDR Rescue

## 1. Database technology

- Database: PostgreSQL 17
- Primary keys: UUID
- Schema management: Flyway
- ORM: Spring Data JPA / Hibernate
- Flexible structured data: JSONB
- Timestamps: TIMESTAMPTZ
- Database timezone handling: Store timezone-aware timestamps; apply `Asia/Kolkata` for delivery scheduling rules.

The database is designed for a modular monolith using Spring Boot.

## 2. Entity relationships

```mermaid
erDiagram
    BRANDS ||--o{ BRAND_CONFIGS : has
    BRANDS ||--o{ SHIPMENTS : owns
    SHIPMENTS ||--o{ NDR_EVENTS : receives
    NDR_EVENTS ||--o| CONVERSATIONS : starts
    SHIPMENTS ||--o{ CONVERSATIONS : has
    CONVERSATIONS ||--o{ MESSAGES : contains
    CONVERSATIONS ||--o{ SHIPMENT_OUTCOMES : produces
    CONVERSATIONS ||--o{ TMS_OPERATIONS : triggers
    SHIPMENTS ||--o{ TMS_OPERATIONS : receives
    SHIPMENTS ||--o{ TIMELINE_EVENTS : records
    BRANDS ||--o{ CUSTOMER_OPT_OUTS : maintains
    BRANDS ||--o{ OUTBOX_EVENTS : queues
    CONVERSATIONS ||--o{ OUTBOX_EVENTS : schedules
```

## 3. Table definitions

### 3.1 brands

Stores each D2C brand using the platform.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| name | VARCHAR(150) | NOT NULL |
| code | VARCHAR(60) | UNIQUE, NOT NULL |
| is_active | BOOLEAN | NOT NULL, DEFAULT TRUE |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

### 3.2 brand_configs

Stores versioned brand-specific agent configuration.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| config_version | INTEGER | NOT NULL |
| tone | VARCHAR(30) | NOT NULL |
| allowed_languages | JSONB | NOT NULL |
| allowed_actions | JSONB | NOT NULL |
| reminder_enabled | BOOLEAN | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

Unique constraint: `(brand_id, config_version)`.

A conversation should retain the configuration version used when it starts.

### 3.3 shipments

Stores the latest known shipment information.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| awb | VARCHAR(80) | NOT NULL |
| customer_name | VARCHAR(150) | Nullable |
| customer_phone_encrypted | TEXT | Nullable |
| customer_phone_hash | VARCHAR(128) | Nullable |
| preferred_language | VARCHAR(20) | Nullable |
| payment_mode | VARCHAR(30) | Nullable |
| cod_amount | NUMERIC(10,2) | Nullable |
| address_line1 | TEXT | Nullable |
| landmark | TEXT | Nullable |
| city | VARCHAR(100) | Nullable |
| pincode | VARCHAR(10) | Nullable |
| tms_status | VARCHAR(40) | Nullable |
| tms_opted_out | BOOLEAN | NOT NULL, DEFAULT FALSE |
| last_synced_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

Unique constraint: `(brand_id, awb)`.

### 3.4 ndr_events

Stores each NDR event received from the TMS.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| shipment_id | UUID | FK → shipments.id |
| tms_ndr_id | VARCHAR(100) | NOT NULL |
| reason_code | VARCHAR(60) | NOT NULL |
| courier_remark | TEXT | Nullable |
| attempt_no | INTEGER | NOT NULL |
| attempted_at | TIMESTAMPTZ | Nullable |
| source | VARCHAR(20) | NOT NULL |
| received_at | TIMESTAMPTZ | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

Unique constraint: `(brand_id, tms_ndr_id)`.

`source` identifies POLLING or WEBHOOK.

### 3.5 conversations

Tracks the lifecycle of customer interactions.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| shipment_id | UUID | FK → shipments.id |
| ndr_event_id | UUID | FK → ndr_events.id, UNIQUE |
| config_id | UUID | FK → brand_configs.id |
| status | VARCHAR(40) | NOT NULL |
| language | VARCHAR(20) | Nullable |
| channel | VARCHAR(30) | NOT NULL |
| started_at | TIMESTAMPTZ | NOT NULL |
| last_message_at | TIMESTAMPTZ | Nullable |
| reminder_sent_at | TIMESTAMPTZ | Nullable |
| closed_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

One conversation is allowed per NDR event.

Conversation states:

- INITIATED
- AWAITING_CUSTOMER
- COLLECTING_INFORMATION
- AWAITING_CONFIRMATION
- PROCESSING_ACTION
- RESOLVED
- ESCALATED
- CLOSED_REFUSED
- CLOSED_ABUSIVE
- OPTED_OUT
- EXPIRED

### 3.6 messages

Stores inbound and outbound messages.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| conversation_id | UUID | FK → conversations.id |
| direction | VARCHAR(10) | NOT NULL |
| sender_type | VARCHAR(20) | NOT NULL |
| message_text | TEXT | NOT NULL |
| detected_intent | VARCHAR(60) | Nullable |
| language | VARCHAR(20) | Nullable |
| delivery_status | VARCHAR(20) | NOT NULL |
| external_message_id | VARCHAR(150) | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |

Messages are append-only. Corrections and follow-up messages create new records.

### 3.7 shipment_outcomes

Stores structured resolution decisions.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| conversation_id | UUID | FK → conversations.id |
| shipment_id | UUID | FK → shipments.id |
| outcome_type | VARCHAR(40) | NOT NULL |
| outcome_data | JSONB | NOT NULL |
| customer_confirmed | BOOLEAN | NOT NULL, DEFAULT FALSE |
| status | VARCHAR(30) | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

Outcome types include REATTEMPT, ADDRESS_UPDATE, PREPAID, RTO, and ESCALATION.

Outcome statuses include PROPOSED, CONFIRMED, COMPLETED, and FAILED.

Customer confirmation does not imply successful TMS write-back.

### 3.8 tms_operations

Tracks every write operation sent to the TMS.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| shipment_id | UUID | FK → shipments.id |
| conversation_id | UUID | FK → conversations.id |
| outcome_id | UUID | FK → shipment_outcomes.id, nullable |
| operation_type | VARCHAR(40) | NOT NULL |
| idempotency_key | VARCHAR(150) | NOT NULL |
| request_payload | JSONB | NOT NULL |
| response_payload | JSONB | Nullable |
| status | VARCHAR(20) | NOT NULL |
| attempt_count | INTEGER | NOT NULL, DEFAULT 0 |
| last_error | TEXT | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

Unique constraint: `(brand_id, idempotency_key)`.

Statuses:

- PENDING
- IN_PROGRESS
- SUCCEEDED
- FAILED
- UNKNOWN

UNKNOWN represents an uncertain external result that requires reconciliation before another write is attempted.

### 3.9 timeline_events

Maintains an append-only shipment activity history.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| shipment_id | UUID | FK → shipments.id |
| event_type | VARCHAR(50) | NOT NULL |
| description | TEXT | NOT NULL |
| metadata | JSONB | Nullable |
| source | VARCHAR(30) | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

Examples: NDR_RECEIVED, CONVERSATION_STARTED, MESSAGE_SENT, ADDRESS_UPDATED, REATTEMPT_SCHEDULED, RTO_CONFIRMED, CUSTOMER_OPTED_OUT.

### 3.10 customer_opt_outs

Stores customer communication preferences.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| customer_phone_hash | VARCHAR(128) | NOT NULL |
| reason | VARCHAR(40) | NOT NULL |
| opted_out_at | TIMESTAMPTZ | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

Unique constraint: `(brand_id, customer_phone_hash)`.

Use a keyed HMAC hash for matching phone identities. Do not store plain phone numbers in this table.

### 3.11 outbox_events

Stores durable background tasks.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| brand_id | UUID | FK → brands.id |
| conversation_id | UUID | Nullable FK → conversations.id |
| event_type | VARCHAR(50) | NOT NULL |
| payload | JSONB | NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| attempt_count | INTEGER | NOT NULL, DEFAULT 0 |
| next_attempt_at | TIMESTAMPTZ | Nullable |
| locked_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |
| completed_at | TIMESTAMPTZ | Nullable |

Used for reliable message delivery, TMS operation processing, and reminders.

## 4. Indexing strategy

| Table | Index |
|---|---|
| shipments | UNIQUE `(brand_id, awb)` |
| shipments | `(brand_id, tms_status)` |
| ndr_events | UNIQUE `(brand_id, tms_ndr_id)` |
| ndr_events | `(shipment_id, attempted_at)` |
| conversations | UNIQUE `(ndr_event_id)` |
| conversations | `(brand_id, status, updated_at)` |
| messages | `(conversation_id, created_at)` |
| tms_operations | UNIQUE `(brand_id, idempotency_key)` |
| tms_operations | `(status, updated_at)` |
| timeline_events | `(shipment_id, created_at)` |
| customer_opt_outs | UNIQUE `(brand_id, customer_phone_hash)` |
| outbox_events | `(status, next_attempt_at)` |

## 5. Database integrity and safety rules

1. Use foreign keys to maintain referential integrity.
2. Use UUID primary keys for internal entities.
3. Use CHECK constraints for valid status values and non-negative counters.
4. Use unique constraints to prevent duplicate shipments, NDR events, conversations, and TMS operations.
5. Store postal codes as strings.
6. Use TIMESTAMPTZ for timestamps.
7. Keep shipment, conversation, outcome, and TMS operation statuses separate.
8. Never treat customer confirmation as proof of successful TMS write-back.
9. Never retry an uncertain TMS operation with a new idempotency key.
10. Check opt-out status before every outbound message.
11. Keep messages and timeline events append-only.
12. Encrypt sensitive customer data and redact it from LLM prompts and logs.
13. Do not keep database transactions open while waiting for external HTTP or LLM calls.
14. Use an outbox for durable background work.

## 6. Implementation strategy

The database schema will be created using versioned Flyway SQL migrations.

Planned migration sequence:

- V1: Create brands and brand_configs.
- V2: Create shipments and ndr_events.
- V3: Create conversations and messages.
- V4: Create shipment_outcomes and tms_operations.
- V5: Create timeline_events and customer_opt_outs.
- V6: Create outbox_events and supporting indexes.

All future schema changes will be introduced through new migrations instead of modifying migrations that have already been applied.

## 7. Design principle

The database must preserve a reliable audit trail of the complete NDR resolution process:

TMS event → shipment → conversation → customer confirmation → TMS operation → verified result → shipment timeline.

The application must be able to explain what happened, why an action was taken, whether the customer confirmed it, and whether the TMS actually accepted it.