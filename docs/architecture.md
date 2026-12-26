# Dellivery NDR Rescue Agent — System Architecture

## 1. Architecture approach

The application will use a modular monolith built with Java and Spring Boot. Backend responsibilities will be separated into domain modules while sharing one deployment unit and PostgreSQL database.

The frontend will use React, TypeScript and Tailwind CSS. PostgreSQL will persist shipment data, NDR events, conversations, messages, operations and timelines.

External systems:
- Dellivery mock TMS API.
- LLM provider for language understanding and response generation.
- Customer-facing web chat.
- Operations dashboard.

## 2. High-level architecture

```mermaid
flowchart TD
    TMS[Mock Dellivery TMS]
    CHAT[Customer Web Chat]
    OPS[Operations Console]
    EVAL[Evaluation API]

    subgraph BACKEND[Spring Boot Modular Monolith]
        INGEST[NDR Ingestion]
        CONV[Conversation Engine]
        AGENT[AI Agent]
        RES[Resolution and Validation]
        CLIENT[TMS API Client]
        WORKER[Background Workers]
        TIMELINE[Timeline and Metrics]
    end

    DB[(PostgreSQL)]
    LLM[LLM Provider]

    TMS --> INGEST
    INGEST --> DB
    CHAT --> CONV
    CONV --> AGENT
    AGENT <--> LLM
    AGENT --> RES
    RES --> CLIENT
    CLIENT <--> TMS
    CLIENT --> DB
    WORKER <--> DB
    TIMELINE <--> DB
    OPS <--> BACKEND
    EVAL <--> BACKEND
```

## 3. Backend modules

| Module | Responsibilities |
|---|---|
| `ndr` | Poll NDR events, receive webhooks, deduplicate ingestion and track processing. |
| `shipment` | Maintain shipment information, status and customer delivery details. |
| `conversation` | Manage conversation lifecycle, state and message history. |
| `agent` | Perform language detection, intent classification, information extraction and response generation. |
| `resolution` | Apply business rules, validate customer information and authorize shipment actions. |
| `tms` | Handle authentication, API requests, pagination, rate limiting, retries and idempotent writebacks. |
| `timeline` | Maintain an auditable history of shipment and conversation events. |
| `operations` | Provide dashboard data, filters, conversation inspection, human takeover and metrics. |
| `evaluation` | Expose the required evaluation endpoints and test hooks. |
| `notification` | Schedule initial messages, reminders and other permitted outbound communications. |

## 4. Main data flow

### 4.1 NDR ingestion

1. A scheduled worker polls the TMS open-NDR endpoint.
2. It follows the API's `next_page` value until all available pages are processed.
3. Each event is checked against existing records to prevent duplicate ingestion.
4. A shipment and conversation are associated with the NDR.
5. The system checks customer opt-out status before initiating communication.

Webhooks may provide faster notifications, but polling remains the reliable ingestion baseline because webhook delivery can be missed.

### 4.2 Customer conversation

1. The backend initiates a customer conversation.
2. The agent determines the customer's language and the relevant NDR scenario.
3. Customer replies are classified and structured information is extracted.
4. The backend validates the proposed action.
5. Consequential changes require appropriate customer confirmation.
6. The agent communicates the result in the customer's language.

### 4.3 Resolution and TMS writeback

Supported actions:

- Schedule a delivery reattempt.
- Correct an address after pincode validity and serviceability checks.
- Switch a COD order to prepaid by requesting the payment link.
- Confirm RTO after explicit customer refusal and confirmation.
- Record customer opt-out and prevent further communication.

The TMS client will use:
- Bounded retries with exponential backoff and jitter.
- Rate limiting respecting the 30 requests/minute API limit.
- Pagination using the returned next-page value.
- Idempotency keys for write operations.
- Durable operation records and reconciliation for uncertain responses.

A payment link being sent must not be treated as proof of successful payment.

## 5. Conversation state management

The conversation engine will use explicit states rather than allowing the LLM to manage the workflow freely.

Initial states:

- `INITIATED`
- `AWAITING_CUSTOMER`
- `COLLECTING_INFORMATION`
- `AWAITING_CONFIRMATION`
- `PROCESSING_ACTION`
- `RESOLVED`
- `ESCALATED`
- `CLOSED_REFUSED`
- `CLOSED_ABUSIVE`
- `OPTED_OUT`
- `EXPIRED`

Every state transition must be validated by application logic and recorded in the conversation history.

## 6. AI and business-rule boundary

The LLM will be used for:
- Language detection.
- Intent classification.
- Structured information extraction.
- Customer-facing response generation.

Java application logic will control:
- Pincode serviceability validation.
- Date and delivery-slot validation.
- Sunday restrictions.
- Customer confirmation requirements.
- Authorization of TMS operations.
- Opt-out enforcement.
- Idempotency and retry behavior.

Personal information will be masked before being included in LLM prompts or application logs wherever possible.

The system must never promise refunds or discounts.

## 7. Database responsibilities

PostgreSQL will persist:

- Shipments.
- NDR events.
- Conversations.
- Messages.
- Shipment outcomes.
- TMS operations.
- Timeline events.
- Brand configuration.
- Customer opt-out records.
- Durable outbound tasks and operation records.

Database migrations will be managed using Flyway.

Shipment status, conversation status and TMS operation status will be stored separately because they represent different aspects of the workflow.

## 8. Frontend responsibilities

### Customer chat

- Display the conversation.
- Send and receive messages.
- Show delivery options and confirmations.
- Display the outcome of an authorized action.

### Operations console

- List NDR shipments.
- Filter by status, brand, reason and language.
- Inspect shipment and conversation timelines.
- View messages and agent decisions.
- Take over conversations.
- Display contacted, resolved, rescued percentage and resolution-time metrics.

## 9. Evaluation API

The following routes must remain available when evaluation mode is enabled:

`POST /api/eval/conversations`

Request:

```json
{
  "awb": "SHIPMENT_AWB",
  "tms_api_key": "TEST_TMS_KEY"
}
```

This starts a conversation for a shipment with an NDR and returns:

```json
{
  "conversation_id": "conversation-id",
  "messages": [
    {
      "text": "Customer-facing message"
    }
  ]
}
```

`POST /api/eval/conversations/{id}/messages`

Request:

```json
{
  "text": "Customer response"
}
```

The endpoint must return the agent's replies after the relevant processing and TMS writeback have completed, or report a clear failure if the operation cannot be completed.

Evaluation mode must be protected by configuration and must not be exposed as an unrestricted production interface.

## 10. Reliability and observability

- Deduplicate polling and webhook events.
- Persist TMS operations before attempting external writes.
- Use idempotency keys for writeback.
- Retry transient failures with bounded backoff.
- Reconcile operations whose outcome is uncertain.
- Maintain shipment and conversation timelines.
- Track processing failures and resolution time.
- Prevent outbound communication after opt-out.
- Provide clear logs with sensitive customer information redacted.