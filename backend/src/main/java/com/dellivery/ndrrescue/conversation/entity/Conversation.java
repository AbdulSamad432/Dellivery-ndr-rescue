
package com.dellivery.ndrrescue.conversation.entity;

import java.time.Instant;
import java.util.UUID;

import com.dellivery.ndrrescue.brand.entity.Brand;
import com.dellivery.ndrrescue.brand.entity.BrandConfig;
import com.dellivery.ndrrescue.ndr.entity.NdrEvent;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "conversations")
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ndr_event_id", nullable = false, unique = true)
    private NdrEvent ndrEvent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "config_id", nullable = false)
    private BrandConfig brandConfig;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ConversationStatus status = ConversationStatus.INITIATED;

    @Column(length = 20)
    private String language;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ConversationChannel channel = ConversationChannel.WEB_CHAT;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "context_data", columnDefinition = "jsonb", nullable = false)
    private ConversationContextData contextData = new ConversationContextData();

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "last_message_at")
    private Instant lastMessageAt;

    @Column(name = "reminder_sent_at")
    private Instant reminderSentAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Conversation() {
    }

    public Conversation(
            Brand brand,
            Shipment shipment,
            NdrEvent ndrEvent,
            BrandConfig brandConfig
    ) {
        this.brand = brand;
        this.shipment = shipment;
        this.ndrEvent = ndrEvent;
        this.brandConfig = brandConfig;
        this.status = ConversationStatus.INITIATED;
        this.channel = ConversationChannel.WEB_CHAT;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        if (startedAt == null) {
            startedAt = now;
        }

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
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

    public Shipment getShipment() {
        return shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public ConversationContextData getContextData() {
    return contextData;
    }

    public void setContextData(ConversationContextData contextData) {
        this.contextData = contextData != null
            ? contextData
            : new ConversationContextData();
    }

    public NdrEvent getNdrEvent() {
        return ndrEvent;
    }

    public void setNdrEvent(NdrEvent ndrEvent) {
        this.ndrEvent = ndrEvent;
    }

    public BrandConfig getBrandConfig() {
        return brandConfig;
    }

    public void setBrandConfig(BrandConfig brandConfig) {
        this.brandConfig = brandConfig;
    }

    public ConversationStatus getStatus() {
        return status;
    }

    public void setStatus(ConversationStatus status) {
        this.status = status;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public ConversationChannel getChannel() {
        return channel;
    }

    public void setChannel(ConversationChannel channel) {
        this.channel = channel;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(Instant lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public Instant getReminderSentAt() {
        return reminderSentAt;
    }

    public void setReminderSentAt(Instant reminderSentAt) {
        this.reminderSentAt = reminderSentAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
