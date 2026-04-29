package com.ship.management.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "weather_alert_settings")
public class WeatherAlertSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String settingName;

    private BigDecimal windSpeedThreshold;

    private BigDecimal waveHeightThreshold;

    private BigDecimal visibilityThreshold;

    private BigDecimal typhoonRadiusThreshold;

    private BigDecimal airTempHighThreshold;

    private BigDecimal airTempLowThreshold;

    private BigDecimal waterTempThreshold;

    private String alertLevel;

    private Boolean enabled;

    private String notifyUsers;

    private String notifyChannels;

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
        if (enabled == null) {
            enabled = true;
        }
        if (alertLevel == null) {
            alertLevel = "WARNING";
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

    public String getSettingName() {
        return settingName;
    }

    public void setSettingName(String settingName) {
        this.settingName = settingName;
    }

    public BigDecimal getWindSpeedThreshold() {
        return windSpeedThreshold;
    }

    public void setWindSpeedThreshold(BigDecimal windSpeedThreshold) {
        this.windSpeedThreshold = windSpeedThreshold;
    }

    public BigDecimal getWaveHeightThreshold() {
        return waveHeightThreshold;
    }

    public void setWaveHeightThreshold(BigDecimal waveHeightThreshold) {
        this.waveHeightThreshold = waveHeightThreshold;
    }

    public BigDecimal getVisibilityThreshold() {
        return visibilityThreshold;
    }

    public void setVisibilityThreshold(BigDecimal visibilityThreshold) {
        this.visibilityThreshold = visibilityThreshold;
    }

    public BigDecimal getTyphoonRadiusThreshold() {
        return typhoonRadiusThreshold;
    }

    public void setTyphoonRadiusThreshold(BigDecimal typhoonRadiusThreshold) {
        this.typhoonRadiusThreshold = typhoonRadiusThreshold;
    }

    public BigDecimal getAirTempHighThreshold() {
        return airTempHighThreshold;
    }

    public void setAirTempHighThreshold(BigDecimal airTempHighThreshold) {
        this.airTempHighThreshold = airTempHighThreshold;
    }

    public BigDecimal getAirTempLowThreshold() {
        return airTempLowThreshold;
    }

    public void setAirTempLowThreshold(BigDecimal airTempLowThreshold) {
        this.airTempLowThreshold = airTempLowThreshold;
    }

    public BigDecimal getWaterTempThreshold() {
        return waterTempThreshold;
    }

    public void setWaterTempThreshold(BigDecimal waterTempThreshold) {
        this.waterTempThreshold = waterTempThreshold;
    }

    public String getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(String alertLevel) {
        this.alertLevel = alertLevel;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getNotifyUsers() {
        return notifyUsers;
    }

    public void setNotifyUsers(String notifyUsers) {
        this.notifyUsers = notifyUsers;
    }

    public String getNotifyChannels() {
        return notifyChannels;
    }

    public void setNotifyChannels(String notifyChannels) {
        this.notifyChannels = notifyChannels;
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
