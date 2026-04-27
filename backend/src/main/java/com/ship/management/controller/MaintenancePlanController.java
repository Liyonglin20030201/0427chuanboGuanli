package com.ship.management.controller;

import com.ship.management.entity.MaintenancePlan;
import com.ship.management.service.MaintenancePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<MaintenancePlan> completePlan(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String result = request.get("result");
            MaintenancePlan completedPlan = maintenancePlanService.completePlan(id, result);
            return ResponseEntity.ok(completedPlan);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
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