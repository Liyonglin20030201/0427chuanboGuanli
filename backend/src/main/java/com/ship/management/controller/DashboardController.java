package com.ship.management.controller;

import com.ship.management.entity.ShipCertificate;
import com.ship.management.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getOverviewStats() {
        Map<String, Object> stats = dashboardService.getOverviewStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/certificates")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getCertificateStatus() {
        Map<String, Object> status = dashboardService.getCertificateStatus();
        return ResponseEntity.ok(status);
    }

    @GetMapping("/certificates/expiring")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<ShipCertificate>> getExpiringCertificates(
            @RequestParam(defaultValue = "30") int days) {
        List<ShipCertificate> certificates = dashboardService.getExpiringCertificatesList(days);
        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/maintenance")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getMaintenanceStats() {
        Map<String, Object> stats = dashboardService.getMaintenanceStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/crew")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getCrewStats() {
        Map<String, Object> stats = dashboardService.getCrewStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/fuel-trend")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getFuelTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> trend = dashboardService.getFuelTrend(startDate, endDate);
        return ResponseEntity.ok(trend);
    }

    @GetMapping("/voyages")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getVoyageStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> stats = dashboardService.getVoyageStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/safety-defects")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getSafetyDefectStats() {
        Map<String, Object> stats = dashboardService.getSafetyDefectStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/health-score")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getOverallHealthScore() {
        Map<String, Object> score = dashboardService.getOverallHealthScore();
        return ResponseEntity.ok(score);
    }

    @GetMapping("/ships-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> getShipListWithStatus() {
        List<Map<String, Object>> ships = dashboardService.getShipListWithStatus();
        return ResponseEntity.ok(ships);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllDashboardData() {
        Map<String, Object> result = new HashMap<>();
        
        result.put("overview", dashboardService.getOverviewStats());
        result.put("certificates", dashboardService.getCertificateStatus());
        result.put("maintenance", dashboardService.getMaintenanceStats());
        result.put("crew", dashboardService.getCrewStats());
        result.put("voyages", dashboardService.getVoyageStats(null, null));
        result.put("safetyDefects", dashboardService.getSafetyDefectStats());
        result.put("healthScore", dashboardService.getOverallHealthScore());
        result.put("shipsStatus", dashboardService.getShipListWithStatus());
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/reports/certificates-expiring")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getCertificatesExpiringReport(
            @RequestParam(defaultValue = "30") int days) {
        Map<String, Object> report = new HashMap<>();
        List<ShipCertificate> certificates = dashboardService.getExpiringCertificatesList(days);
        
        report.put("days", days);
        report.put("count", certificates.size());
        report.put("certificates", certificates);
        report.put("generatedAt", LocalDate.now().toString());
        
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/fuel-monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getFuelMonthlyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> trend = dashboardService.getFuelTrend(startDate, endDate);
        return ResponseEntity.ok(trend);
    }

    @GetMapping("/reports/defects-summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getDefectsSummaryReport() {
        Map<String, Object> report = new HashMap<>();
        
        Map<String, Object> defectStats = dashboardService.getSafetyDefectStats();
        report.put("defectStats", defectStats);
        report.put("generatedAt", LocalDate.now().toString());
        
        return ResponseEntity.ok(report);
    }
}
