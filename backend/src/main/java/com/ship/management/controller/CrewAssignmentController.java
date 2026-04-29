package com.ship.management.controller;

import com.ship.management.entity.CrewAssignment;
import com.ship.management.service.CrewAssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
public class CrewAssignmentController {

    @Autowired
    private CrewAssignmentService crewAssignmentService;

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<CrewAssignment>> getAssignmentsByShip(@PathVariable Long shipId) {
        List<CrewAssignment> assignments = crewAssignmentService.findByShipId(shipId);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/ship/{shipId}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<CrewAssignment>> getActiveAssignmentsByShip(@PathVariable Long shipId) {
        List<CrewAssignment> assignments = crewAssignmentService.findByShipIdAndStatus(shipId, "ACTIVE");
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/crew/{crewMemberId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<CrewAssignment>> getAssignmentsByCrew(@PathVariable Long crewMemberId) {
        List<CrewAssignment> assignments = crewAssignmentService.findByCrewMemberId(crewMemberId);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<CrewAssignment> getAssignmentById(@PathVariable Long id) {
        Optional<CrewAssignment> assignment = crewAssignmentService.findById(id);
        return assignment.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CrewAssignment> createAssignment(
            @RequestParam Long shipId,
            @RequestParam Long crewMemberId,
            @RequestBody CrewAssignment assignment) {
        try {
            CrewAssignment savedAssignment = crewAssignmentService.save(assignment, shipId, crewMemberId);
            return ResponseEntity.ok(savedAssignment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CrewAssignment> updateAssignment(
            @PathVariable Long id,
            @RequestBody CrewAssignment assignmentDetails) {
        try {
            CrewAssignment updatedAssignment = crewAssignmentService.update(id, assignmentDetails);
            return ResponseEntity.ok(updatedAssignment);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        Optional<CrewAssignment> assignment = crewAssignmentService.findById(id);
        if (assignment.isPresent()) {
            crewAssignmentService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}