package com.ship.management.controller;

import com.ship.management.entity.*;
import com.ship.management.service.SafetyInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/safety-inspections")
@CrossOrigin(origins = "*")
public class SafetyInspectionController {

    @Autowired
    private SafetyInspectionService inspectionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SafetyInspection>> getAllInspections() {
        List<SafetyInspection> inspections = inspectionService.findAll();
        return ResponseEntity.ok(inspections);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<SafetyInspection> getInspectionById(@PathVariable Long id) {
        Optional<SafetyInspection> inspection = inspectionService.findById(id);
        return inspection.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SafetyInspection>> getInspectionsByShip(@PathVariable Long shipId) {
        List<SafetyInspection> inspections = inspectionService.findByShipId(shipId);
        return ResponseEntity.ok(inspections);
    }

    @GetMapping("/type/{inspectionType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SafetyInspection>> getInspectionsByType(@PathVariable String inspectionType) {
        List<SafetyInspection> inspections = inspectionService.findByInspectionType(inspectionType);
        return ResponseEntity.ok(inspections);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SafetyInspection>> getInspectionsByStatus(@PathVariable String status) {
        List<SafetyInspection> inspections = inspectionService.findByStatus(status);
        return ResponseEntity.ok(inspections);
    }

    @GetMapping("/number/{inspectionNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<SafetyInspection> getInspectionByNumber(@PathVariable String inspectionNumber) {
        SafetyInspection inspection = inspectionService.findByInspectionNumber(inspectionNumber);
        return inspection != null ? ResponseEntity.ok(inspection) : ResponseEntity.notFound().build();
    }

    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SafetyInspection>> getUpcomingInspections(
            @RequestParam(defaultValue = "30") int daysAhead) {
        List<SafetyInspection> inspections = inspectionService.findUpcomingInspections(daysAhead);
        return ResponseEntity.ok(inspections);
    }

    @GetMapping("/expiring-certificates")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SafetyInspection>> getExpiringCertificates(
            @RequestParam(defaultValue = "30") int daysAhead) {
        List<SafetyInspection> inspections = inspectionService.findExpiringCertificates(daysAhead);
        return ResponseEntity.ok(inspections);
    }

    @PostMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createInspection(
            @PathVariable Long shipId,
            @RequestBody Map<String, Object> request) {
        try {
            SafetyInspection inspection = new SafetyInspection();
            
            if (request.get("inspectionNumber") != null) {
                inspection.setInspectionNumber((String) request.get("inspectionNumber"));
            }
            if (request.get("inspectionType") != null) {
                inspection.setInspectionType((String) request.get("inspectionType"));
            }
            if (request.get("inspectionDate") != null) {
                inspection.setInspectionDate(LocalDate.parse((String) request.get("inspectionDate")));
            }
            if (request.get("inspectionAgency") != null) {
                inspection.setInspectionAgency((String) request.get("inspectionAgency"));
            }
            if (request.get("inspectionLocation") != null) {
                inspection.setInspectionLocation((String) request.get("inspectionLocation"));
            }
            if (request.get("inspectorName") != null) {
                inspection.setInspectorName((String) request.get("inspectorName"));
            }
            if (request.get("overallResult") != null) {
                inspection.setOverallResult((String) request.get("overallResult"));
            }
            if (request.get("nextInspectionDate") != null) {
                inspection.setNextInspectionDate(LocalDate.parse((String) request.get("nextInspectionDate")));
            }
            if (request.get("certificateNumber") != null) {
                inspection.setCertificateNumber((String) request.get("certificateNumber"));
            }
            if (request.get("issueDate") != null) {
                inspection.setIssueDate(LocalDate.parse((String) request.get("issueDate")));
            }
            if (request.get("expiryDate") != null) {
                inspection.setExpiryDate(LocalDate.parse((String) request.get("expiryDate")));
            }
            if (request.get("status") != null) {
                inspection.setStatus((String) request.get("status"));
            }
            if (request.get("description") != null) {
                inspection.setDescription((String) request.get("description"));
            }
            if (request.get("remark") != null) {
                inspection.setRemark((String) request.get("remark"));
            }

            Long assignedToId = request.get("assignedToId") != null ? 
                ((Number) request.get("assignedToId")).longValue() : null;

            SafetyInspection savedInspection = inspectionService.createInspection(inspection, shipId, assignedToId);
            return ResponseEntity.ok(savedInspection);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateInspection(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            SafetyInspection inspectionDetails = new SafetyInspection();
            
            if (request.get("inspectionType") != null) {
                inspectionDetails.setInspectionType((String) request.get("inspectionType"));
            }
            if (request.get("inspectionDate") != null) {
                inspectionDetails.setInspectionDate(LocalDate.parse((String) request.get("inspectionDate")));
            }
            if (request.get("inspectionAgency") != null) {
                inspectionDetails.setInspectionAgency((String) request.get("inspectionAgency"));
            }
            if (request.get("inspectionLocation") != null) {
                inspectionDetails.setInspectionLocation((String) request.get("inspectionLocation"));
            }
            if (request.get("inspectorName") != null) {
                inspectionDetails.setInspectorName((String) request.get("inspectorName"));
            }
            if (request.get("overallResult") != null) {
                inspectionDetails.setOverallResult((String) request.get("overallResult"));
            }
            if (request.get("totalDefects") != null) {
                inspectionDetails.setTotalDefects(((Number) request.get("totalDefects")).intValue());
            }
            if (request.get("criticalDefects") != null) {
                inspectionDetails.setCriticalDefects(((Number) request.get("criticalDefects")).intValue());
            }
            if (request.get("majorDefects") != null) {
                inspectionDetails.setMajorDefects(((Number) request.get("majorDefects")).intValue());
            }
            if (request.get("minorDefects") != null) {
                inspectionDetails.setMinorDefects(((Number) request.get("minorDefects")).intValue());
            }
            if (request.get("nextInspectionDate") != null) {
                inspectionDetails.setNextInspectionDate(LocalDate.parse((String) request.get("nextInspectionDate")));
            }
            if (request.get("certificateNumber") != null) {
                inspectionDetails.setCertificateNumber((String) request.get("certificateNumber"));
            }
            if (request.get("issueDate") != null) {
                inspectionDetails.setIssueDate(LocalDate.parse((String) request.get("issueDate")));
            }
            if (request.get("expiryDate") != null) {
                inspectionDetails.setExpiryDate(LocalDate.parse((String) request.get("expiryDate")));
            }
            if (request.get("status") != null) {
                inspectionDetails.setStatus((String) request.get("status"));
            }
            if (request.get("description") != null) {
                inspectionDetails.setDescription((String) request.get("description"));
            }
            if (request.get("remark") != null) {
                inspectionDetails.setRemark((String) request.get("remark"));
            }

            Long assignedToId = request.get("assignedToId") != null ? 
                ((Number) request.get("assignedToId")).longValue() : null;

            SafetyInspection updatedInspection = inspectionService.updateInspection(id, inspectionDetails, assignedToId);
            return ResponseEntity.ok(updatedInspection);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInspection(@PathVariable Long id) {
        Optional<SafetyInspection> inspection = inspectionService.findById(id);
        if (inspection.isPresent()) {
            inspectionService.deleteInspection(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{inspectionId}/defects")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InspectionDefect>> getDefectsByInspection(@PathVariable Long inspectionId) {
        List<InspectionDefect> defects = inspectionService.getDefectsByInspectionId(inspectionId);
        return ResponseEntity.ok(defects);
    }

    @PostMapping("/{inspectionId}/defects")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> addDefect(
            @PathVariable Long inspectionId,
            @RequestBody Map<String, Object> request) {
        try {
            InspectionDefect defect = new InspectionDefect();
            
            if (request.get("defectSeverity") != null) {
                defect.setDefectSeverity((String) request.get("defectSeverity"));
            }
            if (request.get("defectCategory") != null) {
                defect.setDefectCategory((String) request.get("defectCategory"));
            }
            if (request.get("defectLocation") != null) {
                defect.setDefectLocation((String) request.get("defectLocation"));
            }
            if (request.get("defectDescription") != null) {
                defect.setDefectDescription((String) request.get("defectDescription"));
            }
            if (request.get("requirement") != null) {
                defect.setRequirement((String) request.get("requirement"));
            }
            if (request.get("rectificationDeadline") != null) {
                defect.setRectificationDeadline(LocalDate.parse((String) request.get("rectificationDeadline")));
            }
            if (request.get("status") != null) {
                defect.setStatus((String) request.get("status"));
            }
            if (request.get("rectificationMethod") != null) {
                defect.setRectificationMethod((String) request.get("rectificationMethod"));
            }
            if (request.get("remark") != null) {
                defect.setRemark((String) request.get("remark"));
            }

            Long assignedToId = request.get("assignedToId") != null ? 
                ((Number) request.get("assignedToId")).longValue() : null;

            InspectionDefect savedDefect = inspectionService.addDefect(inspectionId, defect, assignedToId);
            return ResponseEntity.ok(savedDefect);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/defects/{defectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateDefect(
            @PathVariable Long defectId,
            @RequestBody Map<String, Object> request) {
        try {
            InspectionDefect defectDetails = new InspectionDefect();
            
            if (request.get("defectSeverity") != null) {
                defectDetails.setDefectSeverity((String) request.get("defectSeverity"));
            }
            if (request.get("defectCategory") != null) {
                defectDetails.setDefectCategory((String) request.get("defectCategory"));
            }
            if (request.get("defectLocation") != null) {
                defectDetails.setDefectLocation((String) request.get("defectLocation"));
            }
            if (request.get("defectDescription") != null) {
                defectDetails.setDefectDescription((String) request.get("defectDescription"));
            }
            if (request.get("requirement") != null) {
                defectDetails.setRequirement((String) request.get("requirement"));
            }
            if (request.get("rectificationDeadline") != null) {
                defectDetails.setRectificationDeadline(LocalDate.parse((String) request.get("rectificationDeadline")));
            }
            if (request.get("status") != null) {
                defectDetails.setStatus((String) request.get("status"));
            }
            if (request.get("progressPercent") != null) {
                defectDetails.setProgressPercent(((Number) request.get("progressPercent")).intValue());
            }
            if (request.get("rectificationMethod") != null) {
                defectDetails.setRectificationMethod((String) request.get("rectificationMethod"));
            }
            if (request.get("verifyResult") != null) {
                defectDetails.setVerifyResult((String) request.get("verifyResult"));
            }
            if (request.get("verifyRemark") != null) {
                defectDetails.setVerifyRemark((String) request.get("verifyRemark"));
            }
            if (request.get("remark") != null) {
                defectDetails.setRemark((String) request.get("remark"));
            }

            Long assignedToId = request.get("assignedToId") != null ? 
                ((Number) request.get("assignedToId")).longValue() : null;

            InspectionDefect updatedDefect = inspectionService.updateDefect(defectId, defectDetails, assignedToId);
            return ResponseEntity.ok(updatedDefect);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/defects/{defectId}/progress")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateDefectProgress(
            @PathVariable Long defectId,
            @RequestBody Map<String, Object> request) {
        try {
            Integer progressPercent = request.get("progressPercent") != null ? 
                ((Number) request.get("progressPercent")).intValue() : null;
            String content = (String) request.get("content");
            String actionTaken = (String) request.get("actionTaken");

            InspectionDefect updatedDefect = inspectionService.updateDefectProgress(defectId, progressPercent, content, actionTaken);
            return ResponseEntity.ok(updatedDefect);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/defects/{defectId}/verify")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> verifyDefect(
            @PathVariable Long defectId,
            @RequestBody Map<String, Object> request) {
        try {
            String verifyResult = (String) request.get("verifyResult");
            String verifyRemark = (String) request.get("verifyRemark");

            InspectionDefect updatedDefect = inspectionService.verifyDefect(defectId, verifyResult, verifyRemark);
            return ResponseEntity.ok(updatedDefect);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/defects/{defectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDefect(@PathVariable Long defectId) {
        inspectionService.deleteDefect(defectId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/defects/ship/{shipId}/open")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InspectionDefect>> getOpenDefectsByShip(@PathVariable Long shipId) {
        List<InspectionDefect> defects = inspectionService.getOpenDefectsByShipId(shipId);
        return ResponseEntity.ok(defects);
    }

    @GetMapping("/defects/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InspectionDefect>> getOverdueDefects() {
        List<InspectionDefect> defects = inspectionService.getOverdueDefects();
        return ResponseEntity.ok(defects);
    }

    @GetMapping("/defects/overdue/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InspectionDefect>> getOverdueDefectsByShip(@PathVariable Long shipId) {
        List<InspectionDefect> defects = inspectionService.getOverdueDefectsByShipId(shipId);
        return ResponseEntity.ok(defects);
    }

    @GetMapping("/defects/upcoming-deadlines")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InspectionDefect>> getUpcomingDeadlines(
            @RequestParam(defaultValue = "7") int daysAhead) {
        List<InspectionDefect> defects = inspectionService.getUpcomingDeadlines(daysAhead);
        return ResponseEntity.ok(defects);
    }

    @GetMapping("/defects/{defectId}/logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<DefectRectificationLog>> getRectificationLogs(@PathVariable Long defectId) {
        List<DefectRectificationLog> logs = inspectionService.getRectificationLogsByDefectId(defectId);
        return ResponseEntity.ok(logs);
    }

    @PostMapping("/defects/{defectId}/logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> addRectificationLog(
            @PathVariable Long defectId,
            @RequestBody DefectRectificationLog log) {
        try {
            DefectRectificationLog savedLog = inspectionService.addRectificationLog(defectId, log);
            return ResponseEntity.ok(savedLog);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("criticalDefects", inspectionService.countCriticalDefects());
        stats.put("majorDefects", inspectionService.countMajorDefects());
        stats.put("minorDefects", inspectionService.countMinorDefects());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistics/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getStatisticsByShip(@PathVariable Long shipId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("openDefects", inspectionService.countOpenDefectsByShipId(shipId));
        stats.put("overdueDefects", inspectionService.countOverdueDefectsByShipId(shipId));
        return ResponseEntity.ok(stats);
    }
}
