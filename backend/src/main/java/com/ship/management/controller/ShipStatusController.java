package com.ship.management.controller;

import com.ship.management.entity.ShipStatus;
import com.ship.management.service.ShipStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/status")
@CrossOrigin(origins = "*")
public class ShipStatusController {

    @Autowired
    private ShipStatusService shipStatusService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<ShipStatus>> getAllShipStatuses() {
        List<ShipStatus> statuses = shipStatusService.findAll();
        return ResponseEntity.ok(statuses);
    }

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<ShipStatus> getShipStatusByShipId(@PathVariable Long shipId) {
        Optional<ShipStatus> status = shipStatusService.findByShipId(shipId);
        return status.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ShipStatus> updateShipStatus(
            @PathVariable Long shipId,
            @RequestBody ShipStatus statusDetails) {
        try {
            ShipStatus updatedStatus = shipStatusService.updateStatus(shipId, statusDetails);
            return ResponseEntity.ok(updatedStatus);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}