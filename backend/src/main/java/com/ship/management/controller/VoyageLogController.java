package com.ship.management.controller;

import com.ship.management.entity.VoyageLog;
import com.ship.management.service.VoyageLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/voyage-logs")
@CrossOrigin(origins = "*")
public class VoyageLogController {

    @Autowired
    private VoyageLogService voyageLogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyageLog> logPage = voyageLogService.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("logs", logPage.getContent());
        response.put("currentPage", logPage.getNumber());
        response.put("totalItems", logPage.getTotalElements());
        response.put("totalPages", logPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<VoyageLog>> getLogsByShip(@PathVariable Long shipId) {
        List<VoyageLog> logs = voyageLogService.findByShipId(shipId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<VoyageLog> getLogById(@PathVariable Long id) {
        Optional<VoyageLog> log = voyageLogService.findById(id);
        return log.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<VoyageLog> createLog(
            @PathVariable Long shipId,
            @RequestBody VoyageLog voyageLog) {
        try {
            VoyageLog savedLog = voyageLogService.save(voyageLog, shipId);
            return ResponseEntity.ok(savedLog);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<VoyageLog> updateLog(
            @PathVariable Long id,
            @RequestBody VoyageLog logDetails) {
        try {
            VoyageLog updatedLog = voyageLogService.update(id, logDetails);
            return ResponseEntity.ok(updatedLog);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLog(@PathVariable Long id) {
        Optional<VoyageLog> log = voyageLogService.findById(id);
        if (log.isPresent()) {
            voyageLogService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}