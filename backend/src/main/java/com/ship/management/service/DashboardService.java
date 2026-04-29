package com.ship.management.service;

import com.ship.management.entity.*;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class DashboardService {

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private ShipCertificateRepository certificateRepository;

    @Autowired
    private MaintenancePlanRepository maintenanceRepository;

    @Autowired
    private CrewAssignmentRepository crewAssignmentRepository;

    @Autowired
    private FuelConsumptionRepository fuelConsumptionRepository;

    @Autowired
    private VoyagePlanRepository voyagePlanRepository;

    @Autowired
    private SafetyInspectionService inspectionService;

    @Autowired
    private InspectionDefectRepository defectRepository;

    @Autowired
    private SparePartInventoryRepository sparePartRepository;

    public Map<String, Object> getOverviewStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalShips = shipRepository.count();
        stats.put("totalShips", totalShips);
        
        long activeShips = shipRepository.findByStatus("ACTIVE").size();
        stats.put("activeShips", activeShips);
        
        long expiringCertificates = certificateRepository.findExpiring(30).size();
        stats.put("expiringCertificates", expiringCertificates);
        
        long expiredCertificates = certificateRepository.findExpired().size();
        stats.put("expiredCertificates", expiredCertificates);
        
        long pendingMaintenance = maintenanceRepository.findByStatus("PENDING").size();
        stats.put("pendingMaintenance", pendingMaintenance);
        
        long completedMaintenance = maintenanceRepository.findByStatus("COMPLETED").size();
        stats.put("completedMaintenance", completedMaintenance);
        
        long openDefects = defectRepository.findByStatusOrderByRectificationDeadlineAsc("OPEN").size();
        stats.put("openDefects", openDefects);
        
        long overdueDefects = inspectionService.countCriticalDefects();
        stats.put("overdueDefects", overdueDefects);
        
        long lowStockItems = sparePartRepository.findLowStockItems().size();
        stats.put("lowStockItems", lowStockItems);
        
        return stats;
    }

    public Map<String, Object> getCertificateStatus() {
        Map<String, Object> result = new HashMap<>();
        
        List<ShipCertificate> allCertificates = certificateRepository.findAll();
        List<ShipCertificate> expiringSoon = certificateRepository.findExpiring(30);
        List<ShipCertificate> expired = certificateRepository.findExpired();
        
        long validCount = allCertificates.stream()
                .filter(c -> "VALID".equals(c.getStatus()))
                .count();
        long expiringCount = expiringSoon.size();
        long expiredCount = expired.size();
        long warningCount = allCertificates.stream()
                .filter(c -> "WARNING".equals(c.getStatus()))
                .count();
        
        result.put("total", allCertificates.size());
        result.put("valid", validCount);
        result.put("expiringSoon", expiringCount);
        result.put("expired", expiredCount);
        result.put("warning", warningCount);
        
        Map<String, Long> expiryDistribution = new HashMap<>();
        expiryDistribution.put("0-7天", 0L);
        expiryDistribution.put("8-30天", 0L);
        expiryDistribution.put("31-90天", 0L);
        expiryDistribution.put("90天以上", 0L);
        
        LocalDate today = LocalDate.now();
        for (ShipCertificate cert : allCertificates) {
            if (cert.getExpiryDate() != null) {
                long daysUntilExpiry = ChronoUnit.DAYS.between(today, cert.getExpiryDate());
                if (daysUntilExpiry >= 0 && daysUntilExpiry <= 7) {
                    expiryDistribution.put("0-7天", expiryDistribution.get("0-7天") + 1);
                } else if (daysUntilExpiry >= 8 && daysUntilExpiry <= 30) {
                    expiryDistribution.put("8-30天", expiryDistribution.get("8-30天") + 1);
                } else if (daysUntilExpiry >= 31 && daysUntilExpiry <= 90) {
                    expiryDistribution.put("31-90天", expiryDistribution.get("31-90天") + 1);
                } else if (daysUntilExpiry > 90) {
                    expiryDistribution.put("90天以上", expiryDistribution.get("90天以上") + 1);
                }
            }
        }
        result.put("expiryDistribution", expiryDistribution);
        
        return result;
    }

    public Map<String, Object> getMaintenanceStats() {
        Map<String, Object> result = new HashMap<>();
        
        List<MaintenancePlan> allPlans = maintenanceRepository.findAll();
        
        long pendingCount = allPlans.stream()
                .filter(p -> "PENDING".equals(p.getStatus()))
                .count();
        long inProgressCount = allPlans.stream()
                .filter(p -> "IN_PROGRESS".equals(p.getStatus()))
                .count();
        long completedCount = allPlans.stream()
                .filter(p -> "COMPLETED".equals(p.getStatus()))
                .count();
        long cancelledCount = allPlans.stream()
                .filter(p -> "CANCELLED".equals(p.getStatus()))
                .count();
        
        result.put("total", allPlans.size());
        result.put("pending", pendingCount);
        result.put("inProgress", inProgressCount);
        result.put("completed", completedCount);
        result.put("cancelled", cancelledCount);
        
        long totalForCompletion = pendingCount + inProgressCount + completedCount;
        if (totalForCompletion > 0) {
            BigDecimal completionRate = BigDecimal.valueOf(completedCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalForCompletion), 2, RoundingMode.HALF_UP);
            result.put("completionRate", completionRate);
        } else {
            result.put("completionRate", BigDecimal.ZERO);
        }
        
        Map<String, Long> typeDistribution = new HashMap<>();
        for (MaintenancePlan plan : allPlans) {
            String type = plan.getMaintenanceType() != null ? plan.getMaintenanceType() : "其他";
            typeDistribution.put(type, typeDistribution.getOrDefault(type, 0L) + 1);
        }
        result.put("typeDistribution", typeDistribution);
        
        return result;
    }

    public Map<String, Object> getCrewStats() {
        Map<String, Object> result = new HashMap<>();
        
        List<CrewAssignment> activeAssignments = crewAssignmentRepository.findByStatus("ACTIVE");
        List<Ship> allShips = shipRepository.findByStatus("ACTIVE");
        
        result.put("activeAssignments", activeAssignments.size());
        result.put("totalActiveShips", allShips.size());
        
        int shipsWithFullCrew = 0;
        for (Ship ship : allShips) {
            List<CrewAssignment> shipCrew = crewAssignmentRepository.findByShipIdAndStatus(ship.getId(), "ACTIVE");
            if (shipCrew.size() >= 5) {
                shipsWithFullCrew++;
            }
        }
        
        result.put("shipsWithFullCrew", shipsWithFullCrew);
        
        if (!allShips.isEmpty()) {
            BigDecimal crewRate = BigDecimal.valueOf(shipsWithFullCrew)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(allShips.size()), 2, RoundingMode.HALF_UP);
            result.put("crewRate", crewRate);
        } else {
            result.put("crewRate", BigDecimal.ZERO);
        }
        
        return result;
    }

    public Map<String, Object> getFuelTrend(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new HashMap<>();
        
        List<FuelConsumption> consumptions = fuelConsumptionRepository.findAll();
        
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        Map<String, BigDecimal> monthlyTotals = new LinkedHashMap<>();
        Map<String, BigDecimal> monthlyDistances = new LinkedHashMap<>();
        
        for (FuelConsumption consumption : consumptions) {
            if (consumption.getStartTime() != null) {
                LocalDate date = consumption.getStartTime().toLocalDate();
                if ((startDate == null || !date.isBefore(startDate)) && 
                    (endDate == null || !date.isAfter(endDate))) {
                    
                    String monthKey = date.getYear() + "-" + String.format("%02d", date.getMonthValue());
                    
                    BigDecimal total = consumption.getTotalConsumption() != null 
                            ? consumption.getTotalConsumption() : BigDecimal.ZERO;
                    BigDecimal distance = consumption.getVoyageDistance() != null 
                            ? consumption.getVoyageDistance() : BigDecimal.ZERO;
                    
                    monthlyTotals.put(monthKey, monthlyTotals.getOrDefault(monthKey, BigDecimal.ZERO).add(total));
                    monthlyDistances.put(monthKey, monthlyDistances.getOrDefault(monthKey, BigDecimal.ZERO).add(distance));
                }
            }
        }
        
        for (Map.Entry<String, BigDecimal> entry : monthlyTotals.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("month", entry.getKey());
            data.put("totalConsumption", entry.getValue());
            data.put("distance", monthlyDistances.getOrDefault(entry.getKey(), BigDecimal.ZERO));
            
            BigDecimal distance = monthlyDistances.getOrDefault(entry.getKey(), BigDecimal.ZERO);
            if (distance.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal consumptionPerNm = entry.getValue().divide(distance, 4, RoundingMode.HALF_UP);
                data.put("consumptionPerNm", consumptionPerNm);
            } else {
                data.put("consumptionPerNm", BigDecimal.ZERO);
            }
            
            monthlyData.add(data);
        }
        
        result.put("monthlyData", monthlyData);
        
        return result;
    }

    public Map<String, Object> getVoyageStats(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new HashMap<>();
        
        List<VoyagePlan> allPlans = voyagePlanRepository.findAll();
        
        long completedCount = allPlans.stream()
                .filter(p -> "COMPLETED".equals(p.getStatus()))
                .count();
        long inProgressCount = allPlans.stream()
                .filter(p -> "IN_PROGRESS".equals(p.getStatus()))
                .count();
        long scheduledCount = allPlans.stream()
                .filter(p -> "SCHEDULED".equals(p.getStatus()))
                .count();
        long cancelledCount = allPlans.stream()
                .filter(p -> "CANCELLED".equals(p.getStatus()))
                .count();
        
        result.put("total", allPlans.size());
        result.put("completed", completedCount);
        result.put("inProgress", inProgressCount);
        result.put("scheduled", scheduledCount);
        result.put("cancelled", cancelledCount);
        
        long delayedCount = allPlans.stream()
                .filter(p -> p.getDelayHours() != null && p.getDelayHours().compareTo(BigDecimal.ZERO) > 0)
                .count();
        result.put("delayedCount", delayedCount);
        
        if (completedCount > 0) {
            BigDecimal onTimeRate = BigDecimal.valueOf(completedCount - delayedCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(completedCount), 2, RoundingMode.HALF_UP);
            result.put("onTimeRate", onTimeRate);
        } else {
            result.put("onTimeRate", BigDecimal.ZERO);
        }
        
        Map<String, Long> typeDistribution = new HashMap<>();
        for (VoyagePlan plan : allPlans) {
            String type = plan.getVoyageType() != null ? plan.getVoyageType() : "其他";
            typeDistribution.put(type, typeDistribution.getOrDefault(type, 0L) + 1);
        }
        result.put("typeDistribution", typeDistribution);
        
        return result;
    }

    public Map<String, Object> getSafetyDefectStats() {
        Map<String, Object> result = new HashMap<>();
        
        long criticalCount = inspectionService.countCriticalDefects();
        long majorCount = inspectionService.countMajorDefects();
        long minorCount = inspectionService.countMinorDefects();
        
        result.put("critical", criticalCount);
        result.put("major", majorCount);
        result.put("minor", minorCount);
        
        List<InspectionDefect> overdueDefects = defectRepository.findByIsOverdueTrueOrderByRectificationDeadlineAsc();
        result.put("overdue", overdueDefects.size());
        
        List<InspectionDefect> upcomingDeadlines = inspectionService.getUpcomingDeadlines(7);
        result.put("upcoming7Days", upcomingDeadlines.size());
        
        return result;
    }

    public List<ShipCertificate> getExpiringCertificatesList(int days) {
        return certificateRepository.findExpiring(days);
    }

    public Map<String, Object> getOverallHealthScore() {
        Map<String, Object> result = new HashMap<>();
        
        int totalScore = 0;
        int maxScore = 100;
        
        long expiredCerts = certificateRepository.findExpired().size();
        if (expiredCerts == 0) {
            totalScore += 25;
        } else if (expiredCerts <= 2) {
            totalScore += 15;
        } else {
            totalScore += 5;
        }
        
        long overdueDefects = defectRepository.findByIsOverdueTrueOrderByRectificationDeadlineAsc().size();
        if (overdueDefects == 0) {
            totalScore += 25;
        } else if (overdueDefects <= 3) {
            totalScore += 15;
        } else {
            totalScore += 5;
        }
        
        long pendingMaintenance = maintenanceRepository.findByStatus("PENDING").size();
        if (pendingMaintenance == 0) {
            totalScore += 20;
        } else if (pendingMaintenance <= 5) {
            totalScore += 15;
        } else {
            totalScore += 10;
        }
        
        long lowStock = sparePartRepository.findLowStockItems().size();
        if (lowStock == 0) {
            totalScore += 15;
        } else if (lowStock <= 5) {
            totalScore += 10;
        } else {
            totalScore += 5;
        }
        
        List<VoyagePlan> completedPlans = voyagePlanRepository.findByStatusOrderByCreatedAtDesc("COMPLETED");
        if (!completedPlans.isEmpty()) {
            long delayedCount = completedPlans.stream()
                    .filter(p -> p.getDelayHours() != null && p.getDelayHours().compareTo(BigDecimal.ZERO) > 0)
                    .count();
            BigDecimal onTimeRate = BigDecimal.valueOf(completedPlans.size() - delayedCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(completedPlans.size()), 2, RoundingMode.HALF_UP);
            
            if (onTimeRate.compareTo(BigDecimal.valueOf(90)) >= 0) {
                totalScore += 15;
            } else if (onTimeRate.compareTo(BigDecimal.valueOf(70)) >= 0) {
                totalScore += 10;
            } else {
                totalScore += 5;
            }
        } else {
            totalScore += 15;
        }
        
        String healthStatus;
        if (totalScore >= 80) {
            healthStatus = "优秀";
        } else if (totalScore >= 60) {
            healthStatus = "良好";
        } else if (totalScore >= 40) {
            healthStatus = "一般";
        } else {
            healthStatus = "较差";
        }
        
        result.put("score", totalScore);
        result.put("maxScore", maxScore);
        result.put("healthStatus", healthStatus);
        
        return result;
    }

    public List<Map<String, Object>> getShipListWithStatus() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Ship> ships = shipRepository.findByStatus("ACTIVE");
        
        for (Ship ship : ships) {
            Map<String, Object> shipData = new HashMap<>();
            shipData.put("id", ship.getId());
            shipData.put("shipNumber", ship.getShipNumber());
            shipData.put("shipName", ship.getShipName());
            shipData.put("shipType", ship.getShipType());
            shipData.put("tonnage", ship.getTonnage());
            shipData.put("status", ship.getStatus());
            
            long shipExpiredCerts = certificateRepository.findByShipId(ship.getId()).stream()
                    .filter(c -> "EXPIRED".equals(c.getStatus()))
                    .count();
            shipData.put("expiredCertificates", shipExpiredCerts);
            
            long shipOpenDefects = inspectionService.countOpenDefectsByShipId(ship.getId());
            shipData.put("openDefects", shipOpenDefects);
            
            long shipOverdueDefects = inspectionService.countOverdueDefectsByShipId(ship.getId());
            shipData.put("overdueDefects", shipOverdueDefects);
            
            long shipPendingMaintenance = maintenanceRepository.findByShipId(ship.getId()).stream()
                    .filter(p -> "PENDING".equals(p.getStatus()))
                    .count();
            shipData.put("pendingMaintenance", shipPendingMaintenance);
            
            String shipHealth = "正常";
            if (shipExpiredCerts > 0 || shipOverdueDefects > 0) {
                shipHealth = "警告";
            } else if (shipOpenDefects > 0 || shipPendingMaintenance > 5) {
                shipHealth = "注意";
            }
            shipData.put("healthStatus", shipHealth);
            
            result.add(shipData);
        }
        
        return result;
    }
}
