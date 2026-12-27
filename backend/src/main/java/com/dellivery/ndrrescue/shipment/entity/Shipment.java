
package com.dellivery.ndrrescue.shipment.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.dellivery.ndrrescue.brand.entity.Brand;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    name = "shipments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_shipments_brand_awb",
            columnNames = {"brand_id", "awb"}
        ),
        @UniqueConstraint(
            name = "uq_shipments_brand_id",
            columnNames = {"brand_id", "id"}
        )
    }
)
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(name = "awb", nullable = false, length = 80)
    private String awb;

    @Column(name = "customer_name", length = 150)
    private String customerName;

    @Column(name = "customer_phone_encrypted")
    private String customerPhoneEncrypted;

    @Column(name = "customer_phone_hash", length = 128)
    private String customerPhoneHash;

    @Column(name = "preferred_language", length = 20)
    private String preferredLanguage;

    @Column(name = "payment_mode", length = 30)
    private String paymentMode;

    @Column(name = "cod_amount", precision = 10, scale = 2)
    private BigDecimal codAmount;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "landmark")
    private String landmark;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "tms_status", length = 40)
    private String tmsStatus;

    @Column(name = "tms_opted_out", nullable = false)
    private boolean tmsOptedOut = false;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Shipment() {
        // Required by JPA
    }

    public Shipment(Brand brand, String awb) {
        this.brand = brand;
        this.awb = awb;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Brand getBrand() { return brand; }
    public String getAwb() { return awb; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhoneEncrypted() { return customerPhoneEncrypted; }
    public String getCustomerPhoneHash() { return customerPhoneHash; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public String getPaymentMode() { return paymentMode; }
    public BigDecimal getCodAmount() { return codAmount; }
    public String getAddressLine1() { return addressLine1; }
    public String getLandmark() { return landmark; }
    public String getCity() { return city; }
    public String getPincode() { return pincode; }
    public String getTmsStatus() { return tmsStatus; }
    public boolean isTmsOptedOut() { return tmsOptedOut; }
    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setCustomerPhoneEncrypted(String value) { this.customerPhoneEncrypted = value; }
    public void setCustomerPhoneHash(String value) { this.customerPhoneHash = value; }
    public void setPreferredLanguage(String value) { this.preferredLanguage = value; }
    public void setPaymentMode(String value) { this.paymentMode = value; }
    public void setCodAmount(BigDecimal value) { this.codAmount = value; }
    public void setAddressLine1(String value) { this.addressLine1 = value; }
    public void setLandmark(String value) { this.landmark = value; }
    public void setCity(String value) { this.city = value; }
    public void setPincode(String value) { this.pincode = value; }
    public void setTmsStatus(String value) { this.tmsStatus = value; }
    public void setTmsOptedOut(boolean value) { this.tmsOptedOut = value; }
    public void setLastSyncedAt(Instant value) { this.lastSyncedAt = value; }
}
