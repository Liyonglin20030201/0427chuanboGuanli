package com.ship.management.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "spare_part_inventories")
public class SparePartInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String partCode;

    @Column(nullable = false)
    private String partName;

    private String specification;

    private String model;

    private String unit;

    private BigDecimal currentQuantity;

    private BigDecimal reservedQuantity;

    private BigDecimal availableQuantity;

    private BigDecimal minimumStock;

    private BigDecimal maximumStock;

    private BigDecimal unitPrice;

    private BigDecimal totalValue;

    private String supplier;

    private String manufacturer;

    private String warrantyPeriod;

    private LocalDateTime lastReceivedDate;

    private LocalDateTime lastIssuedDate;

    private String location;

    private String status;

    private String alertLevel;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private SparePartCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id")
    private Ship ship;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (currentQuantity == null) currentQuantity = BigDecimal.ZERO;
        if (reservedQuantity == null) reservedQuantity = BigDecimal.ZERO;
        if (availableQuantity == null) {
            availableQuantity = currentQuantity.subtract(reservedQuantity);
        }
        if (status == null) {
            status = "ACTIVE";
        }
        calculateTotals();
        updateAlertLevel();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (currentQuantity == null) currentQuantity = BigDecimal.ZERO;
        if (reservedQuantity == null) reservedQuantity = BigDecimal.ZERO;
        availableQuantity = currentQuantity.subtract(reservedQuantity);
        calculateTotals();
        updateAlertLevel();
    }

    private void calculateTotals() {
        if (unitPrice != null && currentQuantity != null) {
            totalValue = unitPrice.multiply(currentQuantity);
        }
    }

    private void updateAlertLevel() {
        if (minimumStock != null && availableQuantity != null) {
            if (availableQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                alertLevel = "CRITICAL";
            } else if (availableQuantity.compareTo(minimumStock) < 0) {
                alertLevel = "WARNING";
            } else {
                alertLevel = "NORMAL";
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getSpecification() {
        return specification;
    }

    public void setSpecification(String specification) {
        this.specification = specification;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(BigDecimal currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public BigDecimal getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(BigDecimal reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public BigDecimal getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(BigDecimal availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public BigDecimal getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(BigDecimal minimumStock) {
        this.minimumStock = minimumStock;
    }

    public BigDecimal getMaximumStock() {
        return maximumStock;
    }

    public void setMaximumStock(BigDecimal maximumStock) {
        this.maximumStock = maximumStock;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public LocalDateTime getLastReceivedDate() {
        return lastReceivedDate;
    }

    public void setLastReceivedDate(LocalDateTime lastReceivedDate) {
        this.lastReceivedDate = lastReceivedDate;
    }

    public LocalDateTime getLastIssuedDate() {
        return lastIssuedDate;
    }

    public void setLastIssuedDate(LocalDateTime lastIssuedDate) {
        this.lastIssuedDate = lastIssuedDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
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

    public SparePartCategory getCategory() {
        return category;
    }

    public void setCategory(SparePartCategory category) {
        this.category = category;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }
}