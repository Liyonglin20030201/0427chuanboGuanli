package com.ship.management.controller;

import com.ship.management.entity.*;
import com.ship.management.service.FuelManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/fuel")
@CrossOrigin(origins = "*")
public class FuelManagementController {

    @Autowired
    private FuelManagementService fuelManagementService;

    @GetMapping("/refuels")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllRefuels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FuelRefuel> refuelPage = fuelManagementService.findAllRefuels(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", refuelPage.getContent());
        response.put("currentPage", refuelPage.getNumber());
        response.put("totalItems", refuelPage.getTotalElements());
        response.put("totalPages", refuelPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/refuels/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<FuelRefuel>> getRefuelsByShip(@PathVariable Long shipId) {
        List<FuelRefuel> refuels = fuelManagementService.findRefuelsByShipId(shipId);
        return ResponseEntity.ok(refuels);
    }

    @GetMapping("/refuels/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<FuelRefuel> getRefuelById(@PathVariable Long id) {
        Optional<FuelRefuel> refuel = fuelManagementService.findRefuelById(id);
        return refuel.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/refuels/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<FuelRefuel> createRefuel(
            @PathVariable Long shipId,
            @RequestBody FuelRefuel refuel) {
        try {
            FuelRefuel savedRefuel = fuelManagementService.saveRefuel(refuel, shipId);
            return ResponseEntity.ok(savedRefuel);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/refuels/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<FuelRefuel> updateRefuel(
            @PathVariable Long id,
            @RequestBody FuelRefuel refuelDetails) {
        Optional<FuelRefuel> refuel = fuelManagementService.findRefuelById(id);
        if (refuel.isPresent()) {
            FuelRefuel existing = refuel.get();
            existing.setFuelType(refuelDetails.getFuelType());
            existing.setQuantity(refuelDetails.getQuantity());
            existing.setUnitPrice(refuelDetails.getUnitPrice());
            existing.setSupplier(refuelDetails.getSupplier());
            existing.setRefuelTime(refuelDetails.getRefuelTime());
            existing.setLocation(refuelDetails.getLocation());
            existing.setInvoiceNumber(refuelDetails.getInvoiceNumber());
            existing.setOperator(refuelDetails.getOperator());
            existing.setDescription(refuelDetails.getDescription());

            try {
                FuelRefuel updated = fuelManagementService.saveRefuel(existing, 
                        existing.getShip() != null ? existing.getShip().getId() : null);
                return ResponseEntity.ok(updated);
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/refuels/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRefuel(@PathVariable Long id) {
        if (fuelManagementService.findRefuelById(id).isPresent()) {
            fuelManagementService.deleteRefuel(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/consumptions")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllConsumptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FuelConsumption> consumptionPage = fuelManagementService.findAllConsumptions(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", consumptionPage.getContent());
        response.put("currentPage", consumptionPage.getNumber());
        response.put("totalItems", consumptionPage.getTotalElements());
        response.put("totalPages", consumptionPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/consumptions/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<FuelConsumption>> getConsumptionsByShip(@PathVariable Long shipId) {
        List<FuelConsumption> consumptions = fuelManagementService.findConsumptionsByShipId(shipId);
        return ResponseEntity.ok(consumptions);
    }

    @GetMapping("/consumptions/abnormal")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<FuelConsumption>> getAbnormalConsumptions() {
        List<FuelConsumption> consumptions = fuelManagementService.findAbnormalConsumptions();
        return ResponseEntity.ok(consumptions);
    }

    @GetMapping("/consumptions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<FuelConsumption> getConsumptionById(@PathVariable Long id) {
        Optional<FuelConsumption> consumption = fuelManagementService.findConsumptionById(id);
        return consumption.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/consumptions/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<FuelConsumption> createConsumption(
            @PathVariable Long shipId,
            @RequestBody FuelConsumption consumption) {
        try {
            FuelConsumption savedConsumption = fuelManagementService.saveConsumption(consumption, shipId);
            return ResponseEntity.ok(savedConsumption);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/consumptions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteConsumption(@PathVariable Long id) {
        if (fuelManagementService.findConsumptionById(id).isPresent()) {
            fuelManagementService.deleteConsumption(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/running-hours")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllRunningHours(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EngineRunningHours> hoursPage = fuelManagementService.findAllRunningHours(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", hoursPage.getContent());
        response.put("currentPage", hoursPage.getNumber());
        response.put("totalItems", hoursPage.getTotalElements());
        response.put("totalPages", hoursPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/running-hours/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<EngineRunningHours>> getRunningHoursByShip(@PathVariable Long shipId) {
        List<EngineRunningHours> hours = fuelManagementService.findRunningHoursByShipId(shipId);
        return ResponseEntity.ok(hours);
    }

    @GetMapping("/running-hours/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<EngineRunningHours> getRunningHoursById(@PathVariable Long id) {
        Optional<EngineRunningHours> hours = fuelManagementService.findRunningHoursById(id);
        return hours.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/running-hours/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EngineRunningHours> createRunningHours(
            @PathVariable Long shipId,
            @RequestBody EngineRunningHours runningHours) {
        try {
            EngineRunningHours savedHours = fuelManagementService.saveRunningHours(runningHours, shipId);
            return ResponseEntity.ok(savedHours);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/running-hours/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRunningHours(@PathVariable Long id) {
        if (fuelManagementService.findRunningHoursById(id).isPresent()) {
            fuelManagementService.deleteRunningHours(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/settings/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<EnergyEfficiencySetting> getSettingsByShip(@PathVariable Long shipId) {
        Optional<EnergyEfficiencySetting> setting = fuelManagementService.findSettingByShipId(shipId);
        if (setting.isPresent()) {
            return ResponseEntity.ok(setting.get());
        } else {
            return fuelManagementService.findDefaultSetting()
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.ok().build());
        }
    }

    @PostMapping("/settings/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EnergyEfficiencySetting> createSettings(
            @PathVariable Long shipId,
            @RequestBody EnergyEfficiencySetting setting) {
        try {
            EnergyEfficiencySetting savedSetting = fuelManagementService.saveSetting(setting, shipId);
            return ResponseEntity.ok(savedSetting);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/report/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<FuelManagementService.EnergyEfficiencyReport>> generateReport(
            @PathVariable Long shipId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        if (startDate == null) {
            startDate = LocalDateTime.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDateTime.now();
        }
        List<FuelManagementService.EnergyEfficiencyReport> reports = 
                fuelManagementService.generateEfficiencyReport(shipId, startDate, endDate);
        return ResponseEntity.ok(reports);
    }
}