package com.ship.management.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "safety_inspections")
public class SafetyInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "inspection_number", unique = true, nullable = false, length = 100)
    private String inspectionNumber;

    @Column(name = "inspection_type", length = 50)
    private String inspectionType;

    @Column(name = "inspection_date")
    private LocalDate inspectionDate;

    @Column(name = "inspection_agency", length = 200)
    private String inspectionAgency;

    @Column(name = "inspection_location", length = 200)
    private String inspectionLocation;

    @Column(name = "inspector_name", length = 100)
    private String inspectorName;

    @Column(name = "overall_result", length = 50)
    private String overallResult;

    @Column(name = "total_defects")
    private Integer totalDefects;

    @Column(name = "critical_defects")
    private Integer criticalDefects;

    @Column(name = "major_defects")
    private Integer majorDefects;

    @Column(name = "minor_defects")
    private Integer minorDefects;

    @Column(name = "next_inspection_date")
    private LocalDate nextInspectionDate;

    @Column(name = "certificate_number", length = 100)
    private String certificateNumber;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id", nullable = false)
    private Ship ship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private CrewMember assignedTo;

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InspectionDefect> defects = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (inspectionNumber == null || inspectionNumber.isEmpty()) {
            inspectionNumber = "INS-" + System.currentTimeMillis();
        }
        if (totalDefects == null) {
            totalDefects = 0;
        }
        if (criticalDefects == null) {
            criticalDefects = 0;
        }
        if (majorDefects == null) {
            majorDefects = 0;
        }
        if (minorDefects == null) {
            minorDefects = 0;
        }
        if (status == null) {
            status = "OPEN";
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

    public String getInspectionNumber() {
        return inspectionNumber;
    }

    public void setInspectionNumber(String inspectionNumber) {
        this.inspectionNumber = inspectionNumber;
    }

    public String getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(String inspectionType) {
        this.inspectionType = inspectionType;
    }

    public LocalDate getInspectionDate() {
        return inspectionDate;
    }

    public void setInspectionDate(LocalDate inspectionDate) {
        this.inspectionDate = inspectionDate;
    }

    public String getInspectionAgency() {
        return inspectionAgency;
    }

    public void setInspectionAgency(String inspectionAgency) {
        this.inspectionAgency = inspectionAgency;
    }

    public String getInspectionLocation() {
        return inspectionLocation;
    }

    public void setInspectionLocation(String inspectionLocation) {
        this.inspectionLocation = inspectionLocation;
    }

    public String getInspectorName() {
        return inspectorName;
    }

    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
    }

    public String getOverallResult() {
        return overallResult;
    }

    public void setOverallResult(String overallResult) {
        this.overallResult = overallResult;
    }

    public Integer getTotalDefects() {
        return totalDefects;
    }

    public void setTotalDefects(Integer totalDefects) {
        this.totalDefects = totalDefects;
    }

    public Integer getCriticalDefects() {
        return criticalDefects;
    }

    public void setCriticalDefects(Integer criticalDefects) {
        this.criticalDefects = criticalDefects;
    }

    public Integer getMajorDefects() {
        return majorDefects;
    }

    public void setMajorDefects(Integer majorDefects) {
        this.majorDefects = majorDefects;
    }

    public Integer getMinorDefects() {
        return minorDefects;
    }

    public void setMinorDefects(Integer minorDefects) {
        this.minorDefects = minorDefects;
    }

    public LocalDate getNextInspectionDate() {
        return nextInspectionDate;
    }

    public void setNextInspectionDate(LocalDate nextInspectionDate) {
        this.nextInspectionDate = nextInspectionDate;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    public CrewMember getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(CrewMember assignedTo) {
        this.assignedTo = assignedTo;
    }

    public List<InspectionDefect> getDefects() {
        return defects;
    }

    public void setDefects(List<InspectionDefect> defects) {
        this.defects = defects;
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
}
