package com.ship.management.service;

import com.ship.management.entity.*;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class FuelManagementService {

    @Autowired
    private FuelRefuelRepository fuelRefuelRepository;

    @Autowired
    private FuelConsumptionRepository fuelConsumptionRepository;

    @Autowired
    private EngineRunningHoursRepository engineRunningHoursRepository;

    @Autowired
    private EnergyEfficiencySettingRepository energyEfficiencySettingRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private ShipStatusRepository shipStatusRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final BigDecimal CARBON_EMISSION_FACTOR = new BigDecimal("3.16");

    public Page<FuelRefuel> findAllRefuels(Pageable pageable) {
        return fuelRefuelRepository.findAll(pageable);
    }

    public List<FuelRefuel> findRefuelsByShipId(Long shipId) {
        return shipRepository.findById(shipId)
                .map(fuelRefuelRepository::findByShipOrderByRefuelTimeDesc)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
    }

    public Optional<FuelRefuel> findRefuelById(Long id) {
        return fuelRefuelRepository.findById(id);
    }

    @Transactional
    public FuelRefuel saveRefuel(FuelRefuel refuel, Long shipId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        refuel.setShip(ship);

        if (refuel.getRefuelNumber() == null) {
            refuel.setRefuelNumber(generateRefuelNumber(ship));
        }

        if (refuel.getUnitPrice() != null && refuel.getQuantity() != null) {
            refuel.setTotalAmount(refuel.getUnitPrice().multiply(refuel.getQuantity()));
        }

        return fuelRefuelRepository.save(refuel);
    }

    @Transactional
    public void deleteRefuel(Long id) {
        fuelRefuelRepository.deleteById(id);
    }

    public Page<FuelConsumption> findAllConsumptions(Pageable pageable) {
        return fuelConsumptionRepository.findAll(pageable);
    }

    public List<FuelConsumption> findConsumptionsByShipId(Long shipId) {
        return shipRepository.findById(shipId)
                .map(fuelConsumptionRepository::findByShipOrderByStartTimeDesc)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
    }

    public Optional<FuelConsumption> findConsumptionById(Long id) {
        return fuelConsumptionRepository.findById(id);
    }

    @Transactional
    public FuelConsumption saveConsumption(FuelConsumption consumption, Long shipId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        consumption.setShip(ship);

        if (consumption.getConsumptionNumber() == null) {
            consumption.setConsumptionNumber(generateConsumptionNumber(ship));
        }

        calculateConsumptionMetrics(consumption);
        checkAndSetAlertLevel(consumption, ship);

        return fuelConsumptionRepository.save(consumption);
    }

    private void calculateConsumptionMetrics(FuelConsumption consumption) {
        if (consumption.getMainEngineConsumption() == null) {
            consumption.setMainEngineConsumption(BigDecimal.ZERO);
        }
        if (consumption.getAuxEngineConsumption() == null) {
            consumption.setAuxEngineConsumption(BigDecimal.ZERO);
        }
        if (consumption.getBoilerConsumption() == null) {
            consumption.setBoilerConsumption(BigDecimal.ZERO);
        }

        BigDecimal total = consumption.getMainEngineConsumption()
                .add(consumption.getAuxEngineConsumption())
                .add(consumption.getBoilerConsumption());
        consumption.setTotalConsumption(total);

        if (consumption.getVoyageDistance() != null && 
            consumption.getVoyageDistance().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal consumptionPerNM = total.divide(
                    consumption.getVoyageDistance(), 4, RoundingMode.HALF_UP);
            consumption.setConsumptionPerNauticalMile(consumptionPerNM);
        }

        BigDecimal carbonEmission = total.multiply(CARBON_EMISSION_FACTOR);
        consumption.setCarbonEmission(carbonEmission);
    }

    private void checkAndSetAlertLevel(FuelConsumption consumption, Ship ship) {
        if (consumption.getConsumptionPerNauticalMile() == null) {
            return;
        }

        EnergyEfficiencySetting setting = energyEfficiencySettingRepository.findByShip(ship)
                .orElseGet(() -> energyEfficiencySettingRepository.findTopByShipIsNullOrderByIdDesc()
                        .orElse(null));

        if (setting == null || setting.getStandardConsumptionPerNM() == null) {
            consumption.setAlertLevel("NORMAL");
            consumption.setStatus("NORMAL");
            return;
        }

        BigDecimal standard = setting.getStandardConsumptionPerNM();
        BigDecimal actual = consumption.getConsumptionPerNauticalMile();
        BigDecimal difference = actual.subtract(standard);
        BigDecimal percentage = difference.divide(standard, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        BigDecimal warningThreshold = setting.getWarningThresholdPercent() != null ? 
                setting.getWarningThresholdPercent() : new BigDecimal("10");
        BigDecimal alertThreshold = setting.getAlertThresholdPercent() != null ? 
                setting.getAlertThresholdPercent() : new BigDecimal("20");

        if (percentage.compareTo(alertThreshold) >= 0) {
            consumption.setAlertLevel("CRITICAL");
            consumption.setStatus("ALERT");
        } else if (percentage.compareTo(warningThreshold) >= 0) {
            consumption.setAlertLevel("WARNING");
            consumption.setStatus("WARNING");
        } else {
            consumption.setAlertLevel("NORMAL");
            consumption.setStatus("NORMAL");
        }
    }

    @Transactional
    public void deleteConsumption(Long id) {
        fuelConsumptionRepository.deleteById(id);
    }

    public List<FuelConsumption> findAbnormalConsumptions() {
        return fuelConsumptionRepository.findByAlertLevelNotOrderByStartTimeDesc("NORMAL");
    }

    public Page<EngineRunningHours> findAllRunningHours(Pageable pageable) {
        return engineRunningHoursRepository.findAll(pageable);
    }

    public List<EngineRunningHours> findRunningHoursByShipId(Long shipId) {
        return shipRepository.findById(shipId)
                .map(engineRunningHoursRepository::findByShipOrderByRecordTimeDesc)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
    }

    public Optional<EngineRunningHours> findRunningHoursById(Long id) {
        return engineRunningHoursRepository.findById(id);
    }

    @Transactional
    public EngineRunningHours saveRunningHours(EngineRunningHours runningHours, Long shipId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        runningHours.setShip(ship);

        if (runningHours.getRecordNumber() == null) {
            runningHours.setRecordNumber(generateRunningHoursNumber(ship));
        }

        if (runningHours.getPreviousHours() != null && runningHours.getCurrentHours() != null) {
            runningHours.setIncrementHours(
                    runningHours.getCurrentHours().subtract(runningHours.getPreviousHours()));
        }

        return engineRunningHoursRepository.save(runningHours);
    }

    @Transactional
    public void deleteRunningHours(Long id) {
        engineRunningHoursRepository.deleteById(id);
    }

    public Optional<EnergyEfficiencySetting> findSettingByShipId(Long shipId) {
        return shipRepository.findById(shipId)
                .flatMap(energyEfficiencySettingRepository::findByShip);
    }

    public Optional<EnergyEfficiencySetting> findDefaultSetting() {
        return energyEfficiencySettingRepository.findTopByShipIsNullOrderByIdDesc();
    }

    @Transactional
    public EnergyEfficiencySetting saveSetting(EnergyEfficiencySetting setting, Long shipId) {
        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            setting.setShip(ship);
        }

        if (setting.getCarbonEmissionFactor() == null) {
            setting.setCarbonEmissionFactor(CARBON_EMISSION_FACTOR);
        }
        if (setting.getWarningThresholdPercent() == null) {
            setting.setWarningThresholdPercent(new BigDecimal("10"));
        }
        if (setting.getAlertThresholdPercent() == null) {
            setting.setAlertThresholdPercent(new BigDecimal("20"));
        }
        if (setting.getAutoAlertEnabled() == null) {
            setting.setAutoAlertEnabled(true);
        }

        return energyEfficiencySettingRepository.save(setting);
    }

    public List<EnergyEfficiencyReport> generateEfficiencyReport(Long shipId, LocalDateTime startDate, LocalDateTime endDate) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));

        List<FuelConsumption> consumptions = fuelConsumptionRepository
                .findByShipAndStartTimeBetweenOrderByStartTimeDesc(ship, startDate, endDate);

        return EnergyEfficiencyReport.fromConsumptions(consumptions, ship);
    }

    private String generateRefuelNumber(Ship ship) {
        String shipNum = ship.getShipNumber() != null ? ship.getShipNumber().replaceAll("[^A-Za-z0-9]", "") : "SHIP";
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        return "FR-" + shipNum + "-" + timestamp;
    }

    private String generateConsumptionNumber(Ship ship) {
        String shipNum = ship.getShipNumber() != null ? ship.getShipNumber().replaceAll("[^A-Za-z0-9]", "") : "SHIP";
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        return "FC-" + shipNum + "-" + timestamp;
    }

    private String generateRunningHoursNumber(Ship ship) {
        String shipNum = ship.getShipNumber() != null ? ship.getShipNumber().replaceAll("[^A-Za-z0-9]", "") : "SHIP";
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        return "RH-" + shipNum + "-" + timestamp;
    }

    public static class EnergyEfficiencyReport {
        private String shipName;
        private String shipNumber;
        private BigDecimal totalFuelConsumption;
        private BigDecimal totalVoyageDistance;
        private BigDecimal averageConsumptionPerNM;
        private BigDecimal totalCarbonEmission;
        private BigDecimal totalMainEngineHours;
        private BigDecimal totalAuxEngineHours;
        private Integer abnormalCount;
        private Integer normalCount;
        private Integer warningCount;
        private Integer criticalCount;

        public static List<EnergyEfficiencyReport> fromConsumptions(
                List<FuelConsumption> consumptions, Ship ship) {
            EnergyEfficiencyReport report = new EnergyEfficiencyReport();
            report.setShipName(ship.getShipName());
            report.setShipNumber(ship.getShipNumber());

            BigDecimal totalConsumption = BigDecimal.ZERO;
            BigDecimal totalDistance = BigDecimal.ZERO;
            BigDecimal totalCarbon = BigDecimal.ZERO;
            int normal = 0, warning = 0, critical = 0;

            for (FuelConsumption c : consumptions) {
                if (c.getTotalConsumption() != null) {
                    totalConsumption = totalConsumption.add(c.getTotalConsumption());
                }
                if (c.getVoyageDistance() != null) {
                    totalDistance = totalDistance.add(c.getVoyageDistance());
                }
                if (c.getCarbonEmission() != null) {
                    totalCarbon = totalCarbon.add(c.getCarbonEmission());
                }

                if ("NORMAL".equals(c.getAlertLevel())) normal++;
                else if ("WARNING".equals(c.getAlertLevel())) warning++;
                else if ("CRITICAL".equals(c.getAlertLevel())) critical++;
            }

            report.setTotalFuelConsumption(totalConsumption);
            report.setTotalVoyageDistance(totalDistance);
            report.setTotalCarbonEmission(totalCarbon);
            report.setNormalCount(normal);
            report.setWarningCount(warning);
            report.setCriticalCount(critical);
            report.setAbnormalCount(warning + critical);

            if (totalDistance.compareTo(BigDecimal.ZERO) > 0) {
                report.setAverageConsumptionPerNM(
                        totalConsumption.divide(totalDistance, 4, RoundingMode.HALF_UP));
            }

            return java.util.Collections.singletonList(report);
        }

        public String getShipName() { return shipName; }
        public void setShipName(String shipName) { this.shipName = shipName; }
        public String getShipNumber() { return shipNumber; }
        public void setShipNumber(String shipNumber) { this.shipNumber = shipNumber; }
        public BigDecimal getTotalFuelConsumption() { return totalFuelConsumption; }
        public void setTotalFuelConsumption(BigDecimal totalFuelConsumption) { this.totalFuelConsumption = totalFuelConsumption; }
        public BigDecimal getTotalVoyageDistance() { return totalVoyageDistance; }
        public void setTotalVoyageDistance(BigDecimal totalVoyageDistance) { this.totalVoyageDistance = totalVoyageDistance; }
        public BigDecimal getAverageConsumptionPerNM() { return averageConsumptionPerNM; }
        public void setAverageConsumptionPerNM(BigDecimal averageConsumptionPerNM) { this.averageConsumptionPerNM = averageConsumptionPerNM; }
        public BigDecimal getTotalCarbonEmission() { return totalCarbonEmission; }
        public void setTotalCarbonEmission(BigDecimal totalCarbonEmission) { this.totalCarbonEmission = totalCarbonEmission; }
        public BigDecimal getTotalMainEngineHours() { return totalMainEngineHours; }
        public void setTotalMainEngineHours(BigDecimal totalMainEngineHours) { this.totalMainEngineHours = totalMainEngineHours; }
        public BigDecimal getTotalAuxEngineHours() { return totalAuxEngineHours; }
        public void setTotalAuxEngineHours(BigDecimal totalAuxEngineHours) { this.totalAuxEngineHours = totalAuxEngineHours; }
        public Integer getAbnormalCount() { return abnormalCount; }
        public void setAbnormalCount(Integer abnormalCount) { this.abnormalCount = abnormalCount; }
        public Integer getNormalCount() { return normalCount; }
        public void setNormalCount(Integer normalCount) { this.normalCount = normalCount; }
        public Integer getWarningCount() { return warningCount; }
        public void setWarningCount(Integer warningCount) { this.warningCount = warningCount; }
        public Integer getCriticalCount() { return criticalCount; }
        public void setCriticalCount(Integer criticalCount) { this.criticalCount = criticalCount; }
    }
}