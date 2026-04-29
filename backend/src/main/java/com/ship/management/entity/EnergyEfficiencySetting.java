package com.ship.management.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "energy_efficiency_settings")
public class EnergyEfficiencySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal standardConsumptionPerNM;

    private BigDecimal warningThresholdPercent;

    private BigDecimal alertThresholdPercent;

    private BigDecimal carbonEmissionFactor;

    private Boolean autoAlertEnabled;

    private String settingType;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id")
    private Ship ship;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (carbonEmissionFactor == null) {
            carbonEmissionFactor = new BigDecimal("3.16");
        }
        if (warningThresholdPercent == null) {
            warningThresholdPercent = new BigDecimal("10");
        }
        if (alertThresholdPercent == null) {
            alertThresholdPercent = new BigDecimal("20");
        }
        if (autoAlertEnabled == null) {
            autoAlertEnabled = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getStandardConsumptionPerNM() {
        return standardConsumptionPerNM;
    }

    public void setStandardConsumptionPerNM(BigDecimal standardConsumptionPerNM) {
        this.standardConsumptionPerNM = standardConsumptionPerNM;
    }

    public BigDecimal getWarningThresholdPercent() {
        return warningThresholdPercent;
    }

    public void setWarningThresholdPercent(BigDecimal warningThresholdPercent) {
        this.warningThresholdPercent = warningThresholdPercent;
    }

    public BigDecimal getAlertThresholdPercent() {
        return alertThresholdPercent;
    }

    public void setAlertThresholdPercent(BigDecimal alertThresholdPercent) {
        this.alertThresholdPercent = alertThresholdPercent;
    }

    public BigDecimal getCarbonEmissionFactor() {
        return carbonEmissionFactor;
    }

    public void setCarbonEmissionFactor(BigDecimal carbonEmissionFactor) {
        this.carbonEmissionFactor = carbonEmissionFactor;
    }

    public Boolean getAutoAlertEnabled() {
        return autoAlertEnabled;
    }

    public void setAutoAlertEnabled(Boolean autoAlertEnabled) {
        this.autoAlertEnabled = autoAlertEnabled;
    }

    public String getSettingType() {
        return settingType;
    }

    public void setSettingType(String settingType) {
        this.settingType = settingType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }
}