
package com.dellivery.ndrrescue.brand.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
    name = "brand_configs",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_brand_config_version",
            columnNames = {"brand_id", "config_version"}
        ),
        @UniqueConstraint(
            name = "uq_brand_configs_brand_id",
            columnNames = {"brand_id", "id"}
        )
    }
)
public class BrandConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(name = "config_version", nullable = false)
    private int configVersion;

    @Column(name = "tone", nullable = false, length = 30)
    private String tone = "friendly";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "allowed_languages", nullable = false, columnDefinition = "jsonb")
    private List<String> allowedLanguages = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "allowed_actions", nullable = false, columnDefinition = "jsonb")
    private List<String> allowedActions = new ArrayList<>();

    @Column(name = "reminder_enabled", nullable = false)
    private boolean reminderEnabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BrandConfig() {
        // Required by JPA
    }

    public BrandConfig(
            Brand brand,
            int configVersion,
            String tone,
            List<String> allowedLanguages,
            List<String> allowedActions,
            boolean reminderEnabled
    ) {
        this.brand = brand;
        this.configVersion = configVersion;
        this.tone = tone;
        this.allowedLanguages = new ArrayList<>(allowedLanguages);
        this.allowedActions = new ArrayList<>(allowedActions);
        this.reminderEnabled = reminderEnabled;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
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

    public int getConfigVersion() {
        return configVersion;
    }

    public void setConfigVersion(int configVersion) {
        this.configVersion = configVersion;
    }

    public String getTone() {
        return tone;
    }

    public void setTone(String tone) {
        this.tone = tone;
    }

    public List<String> getAllowedLanguages() {
        return allowedLanguages;
    }

    public void setAllowedLanguages(List<String> allowedLanguages) {
        this.allowedLanguages = new ArrayList<>(allowedLanguages);
    }

    public List<String> getAllowedActions() {
        return allowedActions;
    }

    public void setAllowedActions(List<String> allowedActions) {
        this.allowedActions = new ArrayList<>(allowedActions);
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
