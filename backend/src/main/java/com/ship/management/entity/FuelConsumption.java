package com.ship.management.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fuel_consumptions")
public class FuelConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String consumptionNumber;

    private String fuelType;

    private BigDecimal mainEngineConsumption;

    private BigDecimal auxEngineConsumption;

    private BigDecimal boilerConsumption;

    private BigDecimal totalConsumption;

    private BigDecimal voyageDistance;

    private BigDecimal averageSpeed;

    private BigDecimal averageDraft;

    private BigDecimal consumptionPerNauticalMile;

    private BigDecimal carbonEmission;

    private String weatherCondition;

    private String seaCondition;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private BigDecimal durationHours;

    private String status;

    private String alertLevel;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id", nullable = false)
    private Ship ship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voyage_log_id")
    private VoyageLog voyageLog;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "NORMAL";
        }
        calculateTotals();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateTotals();
    }

    private void calculateTotals() {
        if (mainEngineConsumption == null) mainEngineConsumption = BigDecimal.ZERO;
        if (auxEngineConsumption == null) auxEngineConsumption = BigDecimal.ZERO;
        if (boilerConsumption == null) boilerConsumption = BigDecimal.ZERO;

        totalConsumption = mainEngineConsumption.add(auxEngineConsumption).add(boilerConsumption);

        if (voyageDistance != null && voyageDistance.compareTo(BigDecimal.ZERO) > 0) {
            consumptionPerNauticalMile = totalConsumption.divide(voyageDistance, 4, BigDecimal.ROUND_HALF_UP);
        }

        if (totalConsumption != null) {
            carbonEmission = totalConsumption.multiply(new BigDecimal("3.16"));
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConsumptionNumber() {
        return consumptionNumber;
    }

    public void setConsumptionNumber(String consumptionNumber) {
        this.consumptionNumber = consumptionNumber;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public BigDecimal getMainEngineConsumption() {
        return mainEngineConsumption;
    }

    public void setMainEngineConsumption(BigDecimal mainEngineConsumption) {
        this.mainEngineConsumption = mainEngineConsumption;
    }

    public BigDecimal getAuxEngineConsumption() {
        return auxEngineConsumption;
    }

    public void setAuxEngineConsumption(BigDecimal auxEngineConsumption) {
        this.auxEngineConsumption = auxEngineConsumption;
    }

    public BigDecimal getBoilerConsumption() {
        return boilerConsumption;
    }

    public void setBoilerConsumption(BigDecimal boilerConsumption) {
        this.boilerConsumption = boilerConsumption;
    }

    public BigDecimal getTotalConsumption() {
        return totalConsumption;
    }

    public void setTotalConsumption(BigDecimal totalConsumption) {
        this.totalConsumption = totalConsumption;
    }

    public BigDecimal getVoyageDistance() {
        return voyageDistance;
    }

    public void setVoyageDistance(BigDecimal voyageDistance) {
        this.voyageDistance = voyageDistance;
    }

    public BigDecimal getAverageSpeed() {
        return averageSpeed;
    }

    public void setAverageSpeed(BigDecimal averageSpeed) {
        this.averageSpeed = averageSpeed;
    }

    public BigDecimal getAverageDraft() {
        return averageDraft;
    }

    public void setAverageDraft(BigDecimal averageDraft) {
        this.averageDraft = averageDraft;
    }

    public BigDecimal getConsumptionPerNauticalMile() {
        return consumptionPerNauticalMile;
    }

    public void setConsumptionPerNauticalMile(BigDecimal consumptionPerNauticalMile) {
        this.consumptionPerNauticalMile = consumptionPerNauticalMile;
    }

    public BigDecimal getCarbonEmission() {
        return carbonEmission;
    }

    public void setCarbonEmission(BigDecimal carbonEmission) {
        this.carbonEmission = carbonEmission;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public String getSeaCondition() {
        return seaCondition;
    }

    public void setSeaCondition(String seaCondition) {
        this.seaCondition = seaCondition;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(BigDecimal durationHours) {
        this.durationHours = durationHours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(String alertLevel) {
        this.alertLevel = alertLevel;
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

    public VoyageLog getVoyageLog() {
        return voyageLog;
    }

    public void setVoyageLog(VoyageLog voyageLog) {
        this.voyageLog = voyageLog;
    }
}