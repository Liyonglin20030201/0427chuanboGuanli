package com.ship.management.controller;

import com.ship.management.entity.CrewMember;
import com.ship.management.service.CrewMemberService;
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
@RequestMapping("/api/crew")
@CrossOrigin(origins = "*")
public class CrewMemberController {

    @Autowired
    private CrewMemberService crewMemberService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllCrew(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CrewMember> crewPage = crewMemberService.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("crew", crewPage.getContent());
        response.put("currentPage", crewPage.getNumber());
        response.put("totalItems", crewPage.getTotalElements());
        response.put("totalPages", crewPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<CrewMember>> getAllCrewList() {
        List<CrewMember> crew = crewMemberService.findAll();
        return ResponseEntity.ok(crew);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<CrewMember> getCrewById(@PathVariable Long id) {
        Optional<CrewMember> crew = crewMemberService.findById(id);
        return crew.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CrewMember> createCrew(@RequestBody CrewMember crewMember) {
        try {
            CrewMember savedCrew = crewMemberService.save(crewMember);
            return ResponseEntity.ok(savedCrew);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CrewMember> updateCrew(@PathVariable Long id, @RequestBody CrewMember crewDetails) {
        Optional<CrewMember> crew = crewMemberService.findById(id);
        if (crew.isPresent()) {
            CrewMember existingCrew = crew.get();
            existingCrew.setEmployeeNumber(crewDetails.getEmployeeNumber());
            existingCrew.setName(crewDetails.getName());
            existingCrew.setGender(crewDetails.getGender());
            existingCrew.setBirthDate(crewDetails.getBirthDate());
            existingCrew.setIdCard(crewDetails.getIdCard());
            existingCrew.setPhone(crewDetails.getPhone());
            existingCrew.setEmail(crewDetails.getEmail());
            existingCrew.setPosition(crewDetails.getPosition());
            existingCrew.setRank(crewDetails.getRank());
            existingCrew.setCertificateType(crewDetails.getCertificateType());
            existingCrew.setCertificateNumber(crewDetails.getCertificateNumber());
            existingCrew.setCertificateExpiry(crewDetails.getCertificateExpiry());
            existingCrew.setStatus(crewDetails.getStatus());
            existingCrew.setDescription(crewDetails.getDescription());

            CrewMember updatedCrew = crewMemberService.save(existingCrew);
            return ResponseEntity.ok(updatedCrew);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCrew(@PathVariable Long id) {
        Optional<CrewMember> crew = crewMemberService.findById(id);
        if (crew.isPresent()) {
            crewMemberService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}