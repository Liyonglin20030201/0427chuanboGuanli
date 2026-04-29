package com.ship.management.controller;

import com.ship.management.entity.MaintenancePlan;
import com.ship.management.entity.MaintenancePlanSparePart;
import com.ship.management.service.MaintenancePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/maintenance")
@CrossOrigin(origins = "*")
public class MaintenancePlanController {

    @Autowired
    private MaintenancePlanService maintenancePlanService;

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<MaintenancePlan>> getPlansByShip(@PathVariable Long shipId) {
        List<MaintenancePlan> plans = maintenancePlanService.findByShipId(shipId);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<MaintenancePlan> getPlanById(@PathVariable Long id) {
        Optional<MaintenancePlan> plan = maintenancePlanService.findById(id);
        return plan.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/upcoming/{days}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<MaintenancePlan>> getUpcomingPlans(@PathVariable int days) {
        List<MaintenancePlan> plans = maintenancePlanService.findUpcomingPlans(days);
        return ResponseEntity.ok(plans);
    }

    @PostMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<MaintenancePlan> createPlan(
            @PathVariable Long shipId,
            @RequestBody MaintenancePlan plan) {
        try {
            MaintenancePlan savedPlan = maintenancePlanService.save(plan, shipId);
            return ResponseEntity.ok(savedPlan);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<MaintenancePlan> updatePlan(
            @PathVariable Long id,
            @RequestBody MaintenancePlan planDetails) {
        try {
            MaintenancePlan updatedPlan = maintenancePlanService.update(id, planDetails);
            return ResponseEntity.ok(updatedPlan);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> completePlan(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String result = request.get("result");
            MaintenancePlan completedPlan = maintenancePlanService.completePlan(id, result);
            return ResponseEntity.ok(completedPlan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/{id}/spare-parts")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<MaintenancePlanSparePart>> getPlanSpareParts(@PathVariable Long id) {
        List<MaintenancePlanSparePart> spareParts = maintenancePlanService.getSparePartsByPlanId(id);
        return ResponseEntity.ok(spareParts);
    }

    @PostMapping("/{id}/spare-parts")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> addSparePartToPlan(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Long sparePartId = ((Number) request.get("sparePartId")).longValue();
            BigDecimal requiredQuantity = new BigDecimal(request.get("requiredQuantity").toString());
            String description = (String) request.get("description");

            MaintenancePlan plan = maintenancePlanService.addSparePartToPlan(id, sparePartId, requiredQuantity, description);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}/spare-parts/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> removeSparePartFromPlan(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        try {
            MaintenancePlan plan = maintenancePlanService.removeSparePartFromPlan(id, itemId);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}/spare-parts/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateSparePartQuantity(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @RequestBody Map<String, Object> request) {
        try {
            BigDecimal newQuantity = new BigDecimal(request.get("requiredQuantity").toString());
            MaintenancePlan plan = maintenancePlanService.updateSparePartQuantity(id, itemId, newQuantity);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        Optional<MaintenancePlan> plan = maintenancePlanService.findById(id);
        if (plan.isPresent()) {
            maintenancePlanService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}