# Dellivery NDR Rescue Agent — Discovery

## 1. Problem and business context

Dellivery serves approximately 2,000 D2C brands. Around 18% of Cash on Delivery (COD) orders fail on the first delivery attempt, creating Non-Delivery Reports (NDRs). Unresolved NDRs can result in Return to Origin (RTO), increasing logistics costs, delaying customer deliveries, and reducing customer satisfaction.

The proposed solution is an AI-assisted NDR resolution agent that contacts customers, understands why delivery failed, collects the information needed to resolve the issue, and performs authorized updates through Dellivery's Transportation Management System (TMS).

The system must support English, Hindi, Hinglish, and Tamil, while providing operations teams with visibility and human takeover capabilities.

## 2. Users and stakeholders

| User | Needs |
|---|---|
| Customer / recipient | Understand the failed delivery, respond in their preferred language, correct delivery details, choose a suitable reattempt, or decline delivery. |
| Operations agent | Monitor unresolved NDRs, inspect conversations and shipment timelines, intervene when necessary, and resolve exceptions. |
| Brand / operations administrator | Configure brand-specific communication preferences and monitor resolution performance. |
| Dellivery operations / business team | Reduce avoidable RTOs, improve delivery success, and control the cost of recovery. |

## 3. Current process and problem areas

A delivery attempt fails and the courier generates an NDR event. Operations must identify the reason, contact the customer, understand the issue, and coordinate the next action.

The main NDR categories in the supplied 2,000-event dataset are:

- Customer not reachable: 757 (37.85%)
- Address issue: 462 (23.10%)
- Future delivery requested: 270 (13.50%)
- Customer refused: 266 (13.30%)
- COD not ready: 245 (12.25%)

The current process is vulnerable to delayed contact, missed follow-ups, language barriers, inconsistent information collection, manual TMS updates, and limited visibility into resolution progress.

The supplied sample conversations also demonstrate the need to handle incorrect addresses, no replies, explicit refusals, abusive messages, off-topic replies, and customer opt-outs safely.

## 4. Proposed solution

Build a centralized NDR rescue platform with:

1. **NDR ingestion:** Poll the TMS for open NDR events as a reliable baseline. Support webhooks as an additional faster event source. Deduplicate events to prevent duplicate conversations.
2. **Customer conversation agent:** Initiate a WhatsApp-style chat experience, understand the failure reason, communicate in the customer's language, and collect the information needed for an authorized resolution.
3. **Validated actions:** Schedule a reattempt, update a serviceable address, send a prepaid payment link, confirm RTO after explicit customer refusal, or record an opt-out.
4. **TMS integration:** Persist authorized actions through the TMS API using idempotent writes, retries, pagination, and rate-limit handling.
5. **Operations console:** Display NDRs, filters, conversation history, shipment timelines, human takeover, and operational metrics.
6. **Evaluation:** Provide the required evaluation endpoints and measure outcome accuracy against the supplied 300 sample conversations.

The LLM will assist with language understanding and response generation. Business rules, validation, action authorization, and TMS write operations will remain under deterministic application control.

## 5. Success metrics

| Metric | Definition |
|---|---|
| RTO rate | Shipments reaching confirmed RTO divided by eligible NDR shipments. |
| Reattempt success rate | Rescheduled shipments successfully delivered divided by shipments with a scheduled reattempt. |
| Rescue rate | Eligible NDR shipments resolved without RTO divided by eligible NDR shipments. |
| Contact rate | NDR customers successfully contacted divided by eligible NDR shipments. |
| Resolution time | Time from NDR creation to a recorded resolution. |
| Outcome accuracy | Correctly classified and actioned sample conversations divided by evaluated conversations. |
| Cost per rescued shipment | Total attributable recovery cost divided by successfully rescued shipments. |

**Operational constraints and targets:**

- Aim to contact customers within 30 minutes of a failed delivery event.
- Schedule reattempts within the TMS-supported three-day window.
- Never schedule a delivery on Sunday.
- Use the supported morning, afternoon, and evening delivery slots.
- Keep the cost per rescued shipment within the finance team's stated ₹10 threshold, while reporting actual costs transparently.

These are operating requirements, not claims of achieved performance. Baseline and pilot results must be measured separately.

## 6. Scope

**In scope**

- Polling and optional webhook-based NDR ingestion.
- English, Hindi, Hinglish, and Tamil conversations.
- Reason-specific resolution flows.
- Reattempt scheduling, address correction with pincode validation, prepaid conversion, RTO confirmation, and opt-out handling.
- One reminder for an unanswered conversation.
- Human takeover and operational visibility.
- Shipment timelines and outcome tracking.
- Retry, rate-limit, pagination, idempotency, and failure handling for TMS operations.
- Required evaluation API endpoints and sample-conversation evaluation.
- PII masking in LLM prompts and application logs.

**Out of scope for the initial pilot**

- Replacing the TMS or courier dispatch system.
- Direct control of courier operations or guaranteed delivery outcomes.
- Issuing refunds, discounts, or compensation.
- Automatically marking a prepaid payment as completed merely because a payment link was sent.
- Unrestricted autonomous decisions or actions outside approved TMS operations.
- Full production WhatsApp Business API onboarding; the initial customer experience will use a testable WhatsApp-style web chat unless a production channel is explicitly integrated.

## 7. Risks and safeguards

| Risk | Mitigation |
|---|---|
| TMS downtime or intermittent 500 responses | Bounded retries with backoff, rate limiting, durable operation records, and reconciliation. |
| Duplicate webhook and polling events | Deduplication using stable event identifiers and idempotent processing. |
| Incorrect address or pincode | Validate pincode validity and serviceability before submitting an address update. |
| Incorrect or premature RTO | Require explicit customer refusal and confirmation before the RTO action. |
| Customer opts out | Treat STOP as an immediate opt-out, cancel pending outbound messages, and prevent further contact. |
| LLM misunderstanding or unsafe promises | Restrict the LLM to interpretation and communication; enforce deterministic business rules and approved actions. Never promise refunds or discounts. |
| Privacy exposure | Mask personal information in prompts and logs; restrict access to customer data. |
| Unanswered or abusive conversations | Send at most one reminder; close or escalate politely according to the conversation state. |

## 8. Pilot acceptance criteria

The pilot is ready for evaluation when:

- All supplied NDR events can be ingested without creating duplicate conversations.
- The agent can handle the supported languages and major NDR scenarios.
- Address updates, reattempts, prepaid requests, RTO confirmations, and opt-outs are correctly validated and written to the TMS.
- Every meaningful conversation and shipment action appears in the timeline.
- Operations users can inspect conversations and take over.
- The required evaluation endpoints return completed agent responses and reflect successful TMS write-backs.
- Safety, privacy, retry, and idempotency tests pass.