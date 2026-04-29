package com.ship.management.service;

import com.ship.management.entity.*;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class SafetyInspectionService {

    @Autowired
    private SafetyInspectionRepository inspectionRepository;

    @Autowired
    private InspectionDefectRepository defectRepository;

    @Autowired
    private DefectAttachmentRepository attachmentRepository;

    @Autowired
    private DefectRectificationLogRepository rectificationLogRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private CrewMemberRepository crewMemberRepository;

    public List<SafetyInspection> findAll() {
        return inspectionRepository.findAll();
    }

    public Optional<SafetyInspection> findById(Long id) {
        return inspectionRepository.findById(id);
    }

    public List<SafetyInspection> findByShipId(Long shipId) {
        return inspectionRepository.findByShipIdOrderByInspectionDateDesc(shipId);
    }

    public List<SafetyInspection> findByInspectionType(String inspectionType) {
        return inspectionRepository.findByInspectionTypeOrderByInspectionDateDesc(inspectionType);
    }

    public List<SafetyInspection> findByStatus(String status) {
        return inspectionRepository.findByStatusOrderByInspectionDateDesc(status);
    }

    public List<SafetyInspection> findByShipIdAndStatus(Long shipId, String status) {
        return inspectionRepository.findByShipIdAndStatusOrderByInspectionDateDesc(shipId, status);
    }

    public SafetyInspection findByInspectionNumber(String inspectionNumber) {
        return inspectionRepository.findByInspectionNumber(inspectionNumber);
    }

    public List<SafetyInspection> findUpcomingInspections(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(daysAhead);
        return inspectionRepository.findUpcomingInspections(today, deadline);
    }

    public List<SafetyInspection> findExpiringCertificates(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(daysAhead);
        return inspectionRepository.findExpiringCertificates(today, deadline);
    }

    @Transactional
    public SafetyInspection createInspection(SafetyInspection inspection, Long shipId, Long assignedToId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        inspection.setShip(ship);

        if (assignedToId != null) {
            CrewMember assignedTo = crewMemberRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("责任船员不存在"));
            inspection.setAssignedTo(assignedTo);
        }

        return inspectionRepository.save(inspection);
    }

    @Transactional
    public SafetyInspection updateInspection(Long id, SafetyInspection inspectionDetails, Long assignedToId) {
        SafetyInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("安全检查记录不存在"));

        inspection.setInspectionType(inspectionDetails.getInspectionType());
        inspection.setInspectionDate(inspectionDetails.getInspectionDate());
        inspection.setInspectionAgency(inspectionDetails.getInspectionAgency());
        inspection.setInspectionLocation(inspectionDetails.getInspectionLocation());
        inspection.setInspectorName(inspectionDetails.getInspectorName());
        inspection.setOverallResult(inspectionDetails.getOverallResult());
        inspection.setTotalDefects(inspectionDetails.getTotalDefects());
        inspection.setCriticalDefects(inspectionDetails.getCriticalDefects());
        inspection.setMajorDefects(inspectionDetails.getMajorDefects());
        inspection.setMinorDefects(inspectionDetails.getMinorDefects());
        inspection.setNextInspectionDate(inspectionDetails.getNextInspectionDate());
        inspection.setCertificateNumber(inspectionDetails.getCertificateNumber());
        inspection.setIssueDate(inspectionDetails.getIssueDate());
        inspection.setExpiryDate(inspectionDetails.getExpiryDate());
        inspection.setStatus(inspectionDetails.getStatus());
        inspection.setDescription(inspectionDetails.getDescription());
        inspection.setRemark(inspectionDetails.getRemark());

        if (assignedToId != null) {
            CrewMember assignedTo = crewMemberRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("责任船员不存在"));
            inspection.setAssignedTo(assignedTo);
        }

        return inspectionRepository.save(inspection);
    }

    @Transactional
    public InspectionDefect addDefect(Long inspectionId, InspectionDefect defect, Long assignedToId) {
        SafetyInspection inspection = inspectionRepository.findById(inspectionId)
                .orElseThrow(() -> new RuntimeException("安全检查记录不存在"));

        defect.setInspection(inspection);
        defect.setShip(inspection.getShip());
        defect.setDiscoveryDate(LocalDate.now());

        if (assignedToId != null) {
            CrewMember assignedTo = crewMemberRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("责任船员不存在"));
            defect.setAssignedTo(assignedTo);
        }

        updateDefectOverdueStatus(defect);

        InspectionDefect savedDefect = defectRepository.save(defect);

        updateInspectionDefectCounts(inspection);

        return savedDefect;
    }

    @Transactional
    public InspectionDefect updateDefect(Long defectId, InspectionDefect defectDetails, Long assignedToId) {
        InspectionDefect defect = defectRepository.findById(defectId)
                .orElseThrow(() -> new RuntimeException("缺陷记录不存在"));

        defect.setDefectSeverity(defectDetails.getDefectSeverity());
        defect.setDefectCategory(defectDetails.getDefectCategory());
        defect.setDefectLocation(defectDetails.getDefectLocation());
        defect.setDefectDescription(defectDetails.getDefectDescription());
        defect.setRequirement(defectDetails.getRequirement());
        defect.setRectificationDeadline(defectDetails.getRectificationDeadline());
        defect.setRectificationMethod(defectDetails.getRectificationMethod());
        defect.setRectificationCost(defectDetails.getRectificationCost());
        defect.setStatus(defectDetails.getStatus());
        defect.setProgressPercent(defectDetails.getProgressPercent());
        defect.setRemark(defectDetails.getRemark());

        if (assignedToId != null) {
            CrewMember assignedTo = crewMemberRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("责任船员不存在"));
            defect.setAssignedTo(assignedTo);
        }

        updateDefectOverdueStatus(defect);

        return defectRepository.save(defect);
    }

    @Transactional
    public InspectionDefect updateDefectProgress(Long defectId, Integer progressPercent, String content, String actionTaken) {
        InspectionDefect defect = defectRepository.findById(defectId)
                .orElseThrow(() -> new RuntimeException("缺陷记录不存在"));

        defect.setProgressPercent(progressPercent);

        if (progressPercent >= 100) {
            defect.setStatus("COMPLETED");
        }

        updateDefectOverdueStatus(defect);

        InspectionDefect savedDefect = defectRepository.save(defect);

        if (content != null || actionTaken != null) {
            DefectRectificationLog log = new DefectRectificationLog();
            log.setDefect(savedDefect);
            log.setLogType("PROGRESS");
            log.setProgressPercent(progressPercent);
            log.setContent(content);
            log.setActionTaken(actionTaken);
            rectificationLogRepository.save(log);
        }

        return savedDefect;
    }

    @Transactional
    public InspectionDefect verifyDefect(Long defectId, String verifyResult, String verifyRemark) {
        InspectionDefect defect = defectRepository.findById(defectId)
                .orElseThrow(() -> new RuntimeException("缺陷记录不存在"));

        defect.setVerifyResult(verifyResult);
        defect.setVerifyDate(LocalDate.now());
        defect.setVerifyRemark(verifyRemark);

        if ("PASS".equals(verifyResult)) {
            defect.setStatus("VERIFIED");
        } else if ("FAIL".equals(verifyResult)) {
            defect.setStatus("OPEN");
        }

        return defectRepository.save(defect);
    }

    public List<InspectionDefect> getDefectsByInspectionId(Long inspectionId) {
        return defectRepository.findByInspectionIdOrderByDefectSeverityAsc(inspectionId);
    }

    public List<InspectionDefect> getOpenDefectsByShipId(Long shipId) {
        return defectRepository.findByShipIdAndStatusOrderByRectificationDeadlineAsc(shipId, "OPEN");
    }

    public List<InspectionDefect> getOverdueDefects() {
        return defectRepository.findByIsOverdueTrueOrderByRectificationDeadlineAsc();
    }

    public List<InspectionDefect> getOverdueDefectsByShipId(Long shipId) {
        return defectRepository.findByShipIdAndIsOverdueTrueOrderByRectificationDeadlineAsc(shipId);
    }

    public List<InspectionDefect> getUpcomingDeadlines(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(daysAhead);
        return defectRepository.findUpcomingDeadlines(today, deadline);
    }

    @Transactional
    public DefectRectificationLog addRectificationLog(Long defectId, DefectRectificationLog log) {
        InspectionDefect defect = defectRepository.findById(defectId)
                .orElseThrow(() -> new RuntimeException("缺陷记录不存在"));

        log.setDefect(defect);

        if (log.getProgressPercent() != null) {
            defect.setProgressPercent(log.getProgressPercent());
            updateDefectOverdueStatus(defect);
            defectRepository.save(defect);
        }

        return rectificationLogRepository.save(log);
    }

    public List<DefectRectificationLog> getRectificationLogsByDefectId(Long defectId) {
        return rectificationLogRepository.findByDefectIdOrderByCreatedAtDesc(defectId);
    }

    @Transactional
    public void updateDefectOverdueStatus(InspectionDefect defect) {
        if (defect.getRectificationDeadline() == null) {
            defect.setIsOverdue(false);
            defect.setDaysRemaining(null);
            return;
        }

        LocalDate today = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(today, defect.getRectificationDeadline());

        defect.setDaysRemaining((int) daysBetween);

        if (daysBetween < 0 && !"COMPLETED".equals(defect.getStatus()) && !"VERIFIED".equals(defect.getStatus())) {
            defect.setIsOverdue(true);
        } else {
            defect.setIsOverdue(false);
        }
    }

    @Transactional
    public void updateInspectionDefectCounts(SafetyInspection inspection) {
        List<InspectionDefect> defects = defectRepository.findByInspectionIdOrderByDefectSeverityAsc(inspection.getId());

        int total = defects.size();
        long critical = defects.stream().filter(d -> "CRITICAL".equals(d.getDefectSeverity())).count();
        long major = defects.stream().filter(d -> "MAJOR".equals(d.getDefectSeverity())).count();
        long minor = defects.stream().filter(d -> "MINOR".equals(d.getDefectSeverity())).count();

        inspection.setTotalDefects(total);
        inspection.setCriticalDefects((int) critical);
        inspection.setMajorDefects((int) major);
        inspection.setMinorDefects((int) minor);

        long openDefects = defects.stream()
                .filter(d -> "OPEN".equals(d.getStatus()) || "IN_PROGRESS".equals(d.getStatus()))
                .count();

        if (openDefects > 0) {
            inspection.setStatus("OPEN");
        } else {
            inspection.setStatus("CLOSED");
        }

        inspectionRepository.save(inspection);
    }

    @Transactional
    public void deleteInspection(Long id) {
        inspectionRepository.deleteById(id);
    }

    @Transactional
    public void deleteDefect(Long defectId) {
        InspectionDefect defect = defectRepository.findById(defectId)
                .orElseThrow(() -> new RuntimeException("缺陷记录不存在"));
        
        SafetyInspection inspection = defect.getInspection();
        defectRepository.deleteById(defectId);
        
        if (inspection != null) {
            updateInspectionDefectCounts(inspection);
        }
    }

    public long countOpenDefectsByShipId(Long shipId) {
        return defectRepository.countByShipIdAndStatus(shipId, "OPEN");
    }

    public long countOverdueDefectsByShipId(Long shipId) {
        return defectRepository.countOverdueByShipId(shipId);
    }

    public long countCriticalDefects() {
        return defectRepository.countBySeverity("CRITICAL");
    }

    public long countMajorDefects() {
        return defectRepository.countBySeverity("MAJOR");
    }

    public long countMinorDefects() {
        return defectRepository.countBySeverity("MINOR");
    }
}
