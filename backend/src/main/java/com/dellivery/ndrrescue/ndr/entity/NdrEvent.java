
package com.dellivery.ndrrescue.ndr.entity;

import java.time.Instant;
import java.util.UUID;

import com.dellivery.ndrrescue.brand.entity.Brand;
import com.dellivery.ndrrescue.shipment.entity.Shipment;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "ndr_events",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_ndr_events_tms_id",
            columnNames = {"brand_id", "tms_ndr_id"}
        ),
        @UniqueConstraint(
            name = "uq_ndr_events_brand_id",
            columnNames = {"brand_id", "id"}
        )
    }
)
public class NdrEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Column(name = "tms_ndr_id", nullable = false, length = 100)
    private String tmsNdrId;

    @Column(name = "reason_code", nullable = false, length = 60)
    private String reasonCode;

    @Column(name = "courier_remark")
    private String courierRemark;

    @Column(name = "attempt_no", nullable = false)
    private int attemptNo;

    @Column(name = "attempted_at")
    private Instant attemptedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private NdrSource source;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected NdrEvent() {
        // Required by JPA
    }

    public NdrEvent(
            Brand brand,
            Shipment shipment,
            String tmsNdrId,
            String reasonCode,
            int attemptNo,
            NdrSource source
    ) {
        this.brand = brand;
        this.shipment = shipment;
        this.tmsNdrId = tmsNdrId;
        this.reasonCode = reasonCode;
        this.attemptNo = attemptNo;
        this.source = source;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.receivedAt = now;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public Brand getBrand() { return brand; }
    public Shipment getShipment() { return shipment; }
    public String getTmsNdrId() { return tmsNdrId; }
    public String getReasonCode() { return reasonCode; }
    public String getCourierRemark() { return courierRemark; }
    public int getAttemptNo() { return attemptNo; }
    public Instant getAttemptedAt() { return attemptedAt; }
    public NdrSource getSource() { return source; }
    public Instant getReceivedAt() { return receivedAt; }
    public Instant getCreatedAt() { return createdAt; }

    public void setCourierRemark(String value) { this.courierRemark = value; }
    public void setAttemptedAt(Instant value) { this.attemptedAt = value; }
}
