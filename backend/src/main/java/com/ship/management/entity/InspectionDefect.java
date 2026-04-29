package com.ship.management.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "inspection_defects")
public class InspectionDefect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "defect_code", unique = true, length = 100)
    private String defectCode;

    @Column(name = "defect_severity", length = 20)
    private String defectSeverity;

    @Column(name = "defect_category", length = 100)
    private String defectCategory;

    @Column(name = "defect_location", length = 200)
    private String defectLocation;

    @Column(name = "defect_description", columnDefinition = "TEXT")
    private String defectDescription;

    @Column(name = "requirement", columnDefinition = "TEXT")
    private String requirement;

    @Column(name = "discovery_date")
    private LocalDate discoveryDate;

    @Column(name = "rectification_deadline")
    private LocalDate rectificationDeadline;

    @Column(name = "rectification_date")
    private LocalDate rectificationDate;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "progress_percent")
    private Integer progressPercent;

    @Column(name = "rectification_method", columnDefinition = "TEXT")
    private String rectificationMethod;

    @Column(name = "rectification_cost")
    private java.math.BigDecimal rectificationCost;

    @Column(name = "verify_result", length = 50)
    private String verifyResult;

    @Column(name = "verify_date")
    private LocalDate verifyDate;

    @Column(name = "verify_remark", columnDefinition = "TEXT")
    private String verifyRemark;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspection_id", nullable = false)
    private SafetyInspection inspection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private CrewMember assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id", nullable = false)
    private Ship ship;

    @OneToMany(mappedBy = "defect", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DefectAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "defect", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DefectRectificationLog> rectificationLogs = new ArrayList<>();

    @Column(name = "is_overdue")
    private Boolean isOverdue;

    @Column(name = "days_remaining")
    private Integer daysRemaining;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (defectCode == null || defectCode.isEmpty()) {
            defectCode = "DEF-" + System.currentTimeMillis();
        }
        if (status == null) {
            status = "OPEN";
        }
        if (progressPercent == null) {
            progressPercent = 0;
        }
        if (isOverdue == null) {
            isOverdue = false;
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

    public String getDefectCode() {
        return defectCode;
    }

    public void setDefectCode(String defectCode) {
        this.defectCode = defectCode;
    }

    public String getDefectSeverity() {
        return defectSeverity;
    }

    public void setDefectSeverity(String defectSeverity) {
        this.defectSeverity = defectSeverity;
    }

    public String getDefectCategory() {
        return defectCategory;
    }

    public void setDefectCategory(String defectCategory) {
        this.defectCategory = defectCategory;
    }

    public String getDefectLocation() {
        return defectLocation;
    }

    public void setDefectLocation(String defectLocation) {
        this.defectLocation = defectLocation;
    }

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    public String getRequirement() {
        return requirement;
    }

    public void setRequirement(String requirement) {
        this.requirement = requirement;
    }

    public LocalDate getDiscoveryDate() {
        return discoveryDate;
    }

    public void setDiscoveryDate(LocalDate discoveryDate) {
        this.discoveryDate = discoveryDate;
    }

    public LocalDate getRectificationDeadline() {
        return rectificationDeadline;
    }

    public void setRectificationDeadline(LocalDate rectificationDeadline) {
        this.rectificationDeadline = rectificationDeadline;
    }

    public LocalDate getRectificationDate() {
        return rectificationDate;
    }

    public void setRectificationDate(LocalDate rectificationDate) {
        this.rectificationDate = rectificationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Integer progressPercent) {
        this.progressPercent = progressPercent;
    }

    public String getRectificationMethod() {
        return rectificationMethod;
    }

    public void setRectificationMethod(String rectificationMethod) {
        this.rectificationMethod = rectificationMethod;
    }

    public java.math.BigDecimal getRectificationCost() {
        return rectificationCost;
    }

    public void setRectificationCost(java.math.BigDecimal rectificationCost) {
        this.rectificationCost = rectificationCost;
    }

    public String getVerifyResult() {
        return verifyResult;
    }

    public void setVerifyResult(String verifyResult) {
        this.verifyResult = verifyResult;
    }

    public LocalDate getVerifyDate() {
        return verifyDate;
    }

    public void setVerifyDate(LocalDate verifyDate) {
        this.verifyDate = verifyDate;
    }

    public String getVerifyRemark() {
        return verifyRemark;
    }

    public void setVerifyRemark(String verifyRemark) {
        this.verifyRemark = verifyRemark;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public SafetyInspection getInspection() {
        return inspection;
    }

    public void setInspection(SafetyInspection inspection) {
        this.inspection = inspection;
    }

    public CrewMember getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(CrewMember assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    public List<DefectAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<DefectAttachment> attachments) {
        this.attachments = attachments;
    }

    public List<DefectRectificationLog> getRectificationLogs() {
        return rectificationLogs;
    }

    public void setRectificationLogs(List<DefectRectificationLog> rectificationLogs) {
        this.rectificationLogs = rectificationLogs;
    }

    public Boolean getIsOverdue() {
        return isOverdue;
    }

    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }

    public Integer getDaysRemaining() {
        return daysRemaining;
    }

    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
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
