package com.ship.management.controller;

import com.ship.management.entity.ShipCertificate;
import com.ship.management.service.ShipCertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/certificates")
@CrossOrigin(origins = "*")
public class ShipCertificateController {

    @Autowired
    private ShipCertificateService certificateService;

    @GetMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<ShipCertificate>> getCertificatesByShip(@PathVariable Long shipId) {
        List<ShipCertificate> certificates = certificateService.findByShipId(shipId);
        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<ShipCertificate> getCertificateById(@PathVariable Long id) {
        Optional<ShipCertificate> certificate = certificateService.findById(id);
        return certificate.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ShipCertificate> createCertificate(
            @PathVariable Long shipId,
            @RequestBody ShipCertificate certificate) {
        try {
            ShipCertificate savedCertificate = certificateService.save(certificate, shipId);
            return ResponseEntity.ok(savedCertificate);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ShipCertificate> updateCertificate(
            @PathVariable Long id,
            @RequestBody ShipCertificate certificateDetails) {
        try {
            ShipCertificate updatedCertificate = certificateService.update(id, certificateDetails);
            return ResponseEntity.ok(updatedCertificate);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCertificate(@PathVariable Long id) {
        Optional<ShipCertificate> certificate = certificateService.findById(id);
        if (certificate.isPresent()) {
            certificateService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, String>> uploadAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            String filePath = certificateService.uploadAttachment(id, file);
            Map<String, String> response = new HashMap<>();
            response.put("message", "上传成功");
            response.put("filePath", filePath);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/expiring/{days}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<ShipCertificate>> getExpiringCertificates(@PathVariable int days) {
        List<ShipCertificate> certificates = certificateService.getExpiringCertificates(days);
        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<ShipCertificate>> getExpiredCertificates() {
        List<ShipCertificate> certificates = certificateService.getExpiredCertificates();
        return ResponseEntity.ok(certificates);
    }
}