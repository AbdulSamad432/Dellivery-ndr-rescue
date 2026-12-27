
package com.dellivery.ndrrescue.resolution.entity;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.dellivery.ndrrescue.conversation.entity.Conversation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "shipment_outcomes",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_outcomes_id_shipment",
            columnNames = {"id", "shipment_id"}
        )
    }
)
public class ShipmentOutcome {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Column(name = "shipment_id", nullable = false)
    private UUID shipmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome_type", nullable = false, length = 40)
    private OutcomeType outcomeType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "outcome_data", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> outcomeData = new LinkedHashMap<>();

    @Column(name = "customer_confirmed", nullable = false)
    private boolean customerConfirmed = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OutcomeStatus status = OutcomeStatus.PROPOSED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ShipmentOutcome() {
    }

    public ShipmentOutcome(
            Conversation conversation,
            OutcomeType outcomeType
    ) {
        this.conversation = conversation;
        this.shipmentId = conversation.getShipment().getId();
        this.outcomeType = outcomeType;
        this.status = OutcomeStatus.PROPOSED;
        this.customerConfirmed = false;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (outcomeData == null) {
            outcomeData = new LinkedHashMap<>();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public UUID getShipmentId() {
        return shipmentId;
    }

    public OutcomeType getOutcomeType() {
        return outcomeType;
    }

    public void setOutcomeType(OutcomeType outcomeType) {
        this.outcomeType = outcomeType;
    }

    public Map<String, Object> getOutcomeData() {
        return outcomeData;
    }

    public void setOutcomeData(Map<String, Object> outcomeData) {
        this.outcomeData = outcomeData;
    }

    public boolean isCustomerConfirmed() {
        return customerConfirmed;
    }

    public void setCustomerConfirmed(boolean customerConfirmed) {
        this.customerConfirmed = customerConfirmed;
    }

    public OutcomeStatus getStatus() {
        return status;
    }

    public void setStatus(OutcomeStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
