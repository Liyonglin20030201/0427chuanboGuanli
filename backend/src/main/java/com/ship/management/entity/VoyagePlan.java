package com.ship.management.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "voyage_plans")
public class VoyagePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String voyageNumber;

    private String voyageType;

    private LocalDateTime plannedDepartureTime;

    private String departurePort;

    private LocalDateTime plannedArrivalTime;

    private String arrivalPort;

    private LocalDateTime actualDepartureTime;

    private LocalDateTime actualArrivalTime;

    private String plannedLoadingStartTime;

    private String plannedLoadingEndTime;

    private String plannedUnloadingStartTime;

    private String plannedUnloadingEndTime;

    private String actualLoadingStartTime;

    private String actualLoadingEndTime;

    private String actualUnloadingStartTime;

    private String actualUnloadingEndTime;

    private String cargoType;

    private BigDecimal cargoWeight;

    private String cargoDescription;

    private String plannedRoute;

    private String actualRoute;

    private BigDecimal delayHours;

    private String delayReason;

    private String delayAnalysis;

    private String status;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id", nullable = false)
    private Ship ship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "captain_id")
    private CrewMember captain;

    @OneToMany(mappedBy = "voyagePlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VoyageLog> voyageLogs = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "DRAFT";
        }
        if (delayHours == null) {
            delayHours = BigDecimal.ZERO;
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

    public String getVoyageNumber() {
        return voyageNumber;
    }

    public void setVoyageNumber(String voyageNumber) {
        this.voyageNumber = voyageNumber;
    }

    public String getVoyageType() {
        return voyageType;
    }

    public void setVoyageType(String voyageType) {
        this.voyageType = voyageType;
    }

    public LocalDateTime getPlannedDepartureTime() {
        return plannedDepartureTime;
    }

    public void setPlannedDepartureTime(LocalDateTime plannedDepartureTime) {
        this.plannedDepartureTime = plannedDepartureTime;
    }

    public String getDeparturePort() {
        return departurePort;
    }

    public void setDeparturePort(String departurePort) {
        this.departurePort = departurePort;
    }

    public LocalDateTime getPlannedArrivalTime() {
        return plannedArrivalTime;
    }

    public void setPlannedArrivalTime(LocalDateTime plannedArrivalTime) {
        this.plannedArrivalTime = plannedArrivalTime;
    }

    public String getArrivalPort() {
        return arrivalPort;
    }

    public void setArrivalPort(String arrivalPort) {
        this.arrivalPort = arrivalPort;
    }

    public LocalDateTime getActualDepartureTime() {
        return actualDepartureTime;
    }

    public void setActualDepartureTime(LocalDateTime actualDepartureTime) {
        this.actualDepartureTime = actualDepartureTime;
    }

    public LocalDateTime getActualArrivalTime() {
        return actualArrivalTime;
    }

    public void setActualArrivalTime(LocalDateTime actualArrivalTime) {
        this.actualArrivalTime = actualArrivalTime;
    }

    public String getPlannedLoadingStartTime() {
        return plannedLoadingStartTime;
    }

    public void setPlannedLoadingStartTime(String plannedLoadingStartTime) {
        this.plannedLoadingStartTime = plannedLoadingStartTime;
    }

    public String getPlannedLoadingEndTime() {
        return plannedLoadingEndTime;
    }

    public void setPlannedLoadingEndTime(String plannedLoadingEndTime) {
        this.plannedLoadingEndTime = plannedLoadingEndTime;
    }

    public String getPlannedUnloadingStartTime() {
        return plannedUnloadingStartTime;
    }

    public void setPlannedUnloadingStartTime(String plannedUnloadingStartTime) {
        this.plannedUnloadingStartTime = plannedUnloadingStartTime;
    }

    public String getPlannedUnloadingEndTime() {
        return plannedUnloadingEndTime;
    }

    public void setPlannedUnloadingEndTime(String plannedUnloadingEndTime) {
        this.plannedUnloadingEndTime = plannedUnloadingEndTime;
    }

    public String getActualLoadingStartTime() {
        return actualLoadingStartTime;
    }

    public void setActualLoadingStartTime(String actualLoadingStartTime) {
        this.actualLoadingStartTime = actualLoadingStartTime;
    }

    public String getActualLoadingEndTime() {
        return actualLoadingEndTime;
    }

    public void setActualLoadingEndTime(String actualLoadingEndTime) {
        this.actualLoadingEndTime = actualLoadingEndTime;
    }

    public String getActualUnloadingStartTime() {
        return actualUnloadingStartTime;
    }

    public void setActualUnloadingStartTime(String actualUnloadingStartTime) {
        this.actualUnloadingStartTime = actualUnloadingStartTime;
    }

    public String getActualUnloadingEndTime() {
        return actualUnloadingEndTime;
    }

    public void setActualUnloadingEndTime(String actualUnloadingEndTime) {
        this.actualUnloadingEndTime = actualUnloadingEndTime;
    }

    public String getCargoType() {
        return cargoType;
    }

    public void setCargoType(String cargoType) {
        this.cargoType = cargoType;
    }

    public BigDecimal getCargoWeight() {
        return cargoWeight;
    }

    public void setCargoWeight(BigDecimal cargoWeight) {
        this.cargoWeight = cargoWeight;
    }

    public String getCargoDescription() {
        return cargoDescription;
    }

    public void setCargoDescription(String cargoDescription) {
        this.cargoDescription = cargoDescription;
    }

    public String getPlannedRoute() {
        return plannedRoute;
    }

    public void setPlannedRoute(String plannedRoute) {
        this.plannedRoute = plannedRoute;
    }

    public String getActualRoute() {
        return actualRoute;
    }

    public void setActualRoute(String actualRoute) {
        this.actualRoute = actualRoute;
    }

    public BigDecimal getDelayHours() {
        return delayHours;
    }

    public void setDelayHours(BigDecimal delayHours) {
        this.delayHours = delayHours;
    }

    public String getDelayReason() {
        return delayReason;
    }

    public void setDelayReason(String delayReason) {
        this.delayReason = delayReason;
    }

    public String getDelayAnalysis() {
        return delayAnalysis;
    }

    public void setDelayAnalysis(String delayAnalysis) {
        this.delayAnalysis = delayAnalysis;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public CrewMember getCaptain() {
        return captain;
    }

    public void setCaptain(CrewMember captain) {
        this.captain = captain;
    }

    public List<VoyageLog> getVoyageLogs() {
        return voyageLogs;
    }

    public void setVoyageLogs(List<VoyageLog> voyageLogs) {
        this.voyageLogs = voyageLogs;
    }
}
