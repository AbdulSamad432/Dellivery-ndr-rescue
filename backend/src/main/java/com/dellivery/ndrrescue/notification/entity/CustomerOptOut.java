
package com.dellivery.ndrrescue.notification.entity;

import java.time.Instant;
import java.util.UUID;

import com.dellivery.ndrrescue.brand.entity.Brand;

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
    name = "customer_opt_outs",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_customer_opt_out_brand_phone",
            columnNames = {"brand_id", "customer_phone_hash"}
        )
    }
)
public class CustomerOptOut {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(name = "customer_phone_hash", nullable = false, length = 128)
    private String customerPhoneHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OptOutReason reason = OptOutReason.STOP;

    @Column(name = "opted_out_at", nullable = false)
    private Instant optedOutAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CustomerOptOut() {
        // Required by JPA
    }

    public CustomerOptOut(
            Brand brand,
            String customerPhoneHash,
            OptOutReason reason
    ) {
        this.brand = brand;
        this.customerPhoneHash = customerPhoneHash;
        this.reason = reason != null ? reason : OptOutReason.STOP;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        if (this.optedOutAt == null) {
            this.optedOutAt = now;
        }

        if (this.createdAt == null) {
            this.createdAt = now;
        }
    }

    public UUID getId() {
        return id;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public String getCustomerPhoneHash() {
        return customerPhoneHash;
    }

    public void setCustomerPhoneHash(String customerPhoneHash) {
        this.customerPhoneHash = customerPhoneHash;
    }

    public OptOutReason getReason() {
        return reason;
    }

    public void setReason(OptOutReason reason) {
        this.reason = reason;
    }

    public Instant getOptedOutAt() {
        return optedOutAt;
    }

    public void setOptedOutAt(Instant optedOutAt) {
        this.optedOutAt = optedOutAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
