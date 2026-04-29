package com.ship.management.controller;

import com.ship.management.entity.VoyageLog;
import com.ship.management.entity.VoyagePlan;
import com.ship.management.service.VoyagePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/voyage-plans")
@CrossOrigin(origins = "*")
public class VoyagePlanController {

    @Autowired
    private VoyagePlanService voyagePlanService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyagePlan> planPage = voyagePlanService.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("plans", planPage.getContent());
        response.put("currentPage", planPage.getNumber());
        response.put("totalItems", planPage.getTotalElements());
        response.put("totalPages", planPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<VoyagePlan>> getPlansByShip(@PathVariable Long shipId) {
        List<VoyagePlan> plans = voyagePlanService.findByShipId(shipId);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/ship/{shipId}/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<VoyagePlan>> getPlansByShipAndStatus(
            @PathVariable Long shipId,
            @PathVariable String status) {
        List<VoyagePlan> plans = voyagePlanService.findByShipIdAndStatus(shipId, status);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<VoyagePlan>> getPlansByStatus(@PathVariable String status) {
        List<VoyagePlan> plans = voyagePlanService.findByStatus(status);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<VoyagePlan> getPlanById(@PathVariable Long id) {
        Optional<VoyagePlan> plan = voyagePlanService.findById(id);
        return plan.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{voyageNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<VoyagePlan> getPlanByNumber(@PathVariable String voyageNumber) {
        VoyagePlan plan = voyagePlanService.findByVoyageNumber(voyageNumber);
        return plan != null ? ResponseEntity.ok(plan) : ResponseEntity.notFound().build();
    }

    @PostMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createPlan(
            @PathVariable Long shipId,
            @RequestBody Map<String, Object> request) {
        try {
            VoyagePlan voyagePlan = new VoyagePlan();
            
            if (request.get("voyageNumber") != null) {
                voyagePlan.setVoyageNumber((String) request.get("voyageNumber"));
            }
            if (request.get("voyageType") != null) {
                voyagePlan.setVoyageType((String) request.get("voyageType"));
            }
            if (request.get("departurePort") != null) {
                voyagePlan.setDeparturePort((String) request.get("departurePort"));
            }
            if (request.get("arrivalPort") != null) {
                voyagePlan.setArrivalPort((String) request.get("arrivalPort"));
            }
            if (request.get("cargoType") != null) {
                voyagePlan.setCargoType((String) request.get("cargoType"));
            }
            if (request.get("cargoWeight") != null) {
                voyagePlan.setCargoWeight(new java.math.BigDecimal(request.get("cargoWeight").toString()));
            }
            if (request.get("cargoDescription") != null) {
                voyagePlan.setCargoDescription((String) request.get("cargoDescription"));
            }
            if (request.get("plannedRoute") != null) {
                voyagePlan.setPlannedRoute((String) request.get("plannedRoute"));
            }
            if (request.get("status") != null) {
                voyagePlan.setStatus((String) request.get("status"));
            }
            if (request.get("description") != null) {
                voyagePlan.setDescription((String) request.get("description"));
            }

            Long captainId = request.get("captainId") != null ? 
                ((Number) request.get("captainId")).longValue() : null;

            VoyagePlan savedPlan = voyagePlanService.save(voyagePlan, shipId, captainId);
            return ResponseEntity.ok(savedPlan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updatePlan(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            VoyagePlan planDetails = new VoyagePlan();
            
            if (request.get("voyageType") != null) {
                planDetails.setVoyageType((String) request.get("voyageType"));
            }
            if (request.get("departurePort") != null) {
                planDetails.setDeparturePort((String) request.get("departurePort"));
            }
            if (request.get("arrivalPort") != null) {
                planDetails.setArrivalPort((String) request.get("arrivalPort"));
            }
            if (request.get("cargoType") != null) {
                planDetails.setCargoType((String) request.get("cargoType"));
            }
            if (request.get("cargoWeight") != null) {
                planDetails.setCargoWeight(new java.math.BigDecimal(request.get("cargoWeight").toString()));
            }
            if (request.get("cargoDescription") != null) {
                planDetails.setCargoDescription((String) request.get("cargoDescription"));
            }
            if (request.get("plannedRoute") != null) {
                planDetails.setPlannedRoute((String) request.get("plannedRoute"));
            }
            if (request.get("actualRoute") != null) {
                planDetails.setActualRoute((String) request.get("actualRoute"));
            }
            if (request.get("delayReason") != null) {
                planDetails.setDelayReason((String) request.get("delayReason"));
            }
            if (request.get("delayAnalysis") != null) {
                planDetails.setDelayAnalysis((String) request.get("delayAnalysis"));
            }
            if (request.get("status") != null) {
                planDetails.setStatus((String) request.get("status"));
            }
            if (request.get("description") != null) {
                planDetails.setDescription((String) request.get("description"));
            }

            Long captainId = request.get("captainId") != null ? 
                ((Number) request.get("captainId")).longValue() : null;

            VoyagePlan updatedPlan = voyagePlanService.update(id, planDetails, captainId);
            return ResponseEntity.ok(updatedPlan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> startVoyage(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {
        try {
            LocalDateTime actualDepartureTime = null;
            if (request != null && request.get("actualDepartureTime") != null) {
                actualDepartureTime = LocalDateTime.parse((String) request.get("actualDepartureTime"));
            }
            VoyagePlan plan = voyagePlanService.startVoyage(id, actualDepartureTime);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> completeVoyage(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            LocalDateTime actualArrivalTime = null;
            if (request.get("actualArrivalTime") != null) {
                actualArrivalTime = LocalDateTime.parse((String) request.get("actualArrivalTime"));
            }
            String actualRoute = (String) request.get("actualRoute");
            String delayReason = (String) request.get("delayReason");
            String delayAnalysis = (String) request.get("delayAnalysis");

            VoyagePlan plan = voyagePlanService.completeVoyage(id, actualArrivalTime, actualRoute, delayReason, delayAnalysis);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> cancelVoyage(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String reason = (String) request.get("reason");
            VoyagePlan plan = voyagePlanService.cancelVoyage(id, reason);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/{id}/logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<VoyageLog>> getVoyageLogs(@PathVariable Long id) {
        List<VoyageLog> logs = voyagePlanService.getVoyageLogsByPlanId(id);
        return ResponseEntity.ok(logs);
    }

    @PostMapping("/{id}/logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> addVoyageLog(
            @PathVariable Long id,
            @RequestBody VoyageLog voyageLog) {
        try {
            VoyageLog savedLog = voyagePlanService.addVoyageLog(id, voyageLog);
            return ResponseEntity.ok(savedLog);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        Optional<VoyagePlan> plan = voyagePlanService.findById(id);
        if (plan.isPresent()) {
            voyagePlanService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
