package com.ship.management.controller;

import com.ship.management.entity.Ship;
import com.ship.management.service.ShipService;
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
@RequestMapping("/api/ships")
@CrossOrigin(origins = "*")
public class ShipController {

    @Autowired
    private ShipService shipService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllShips(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Ship> shipPage = shipService.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("ships", shipPage.getContent());
        response.put("currentPage", shipPage.getNumber());
        response.put("totalItems", shipPage.getTotalElements());
        response.put("totalPages", shipPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<Ship>> getAllShipsList() {
        List<Ship> ships = shipService.findAll();
        return ResponseEntity.ok(ships);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Ship> getShipById(@PathVariable Long id) {
        Optional<Ship> ship = shipService.findById(id);
        return ship.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Ship> createShip(@RequestBody Ship ship) {
        try {
            Ship savedShip = shipService.save(ship);
            return ResponseEntity.ok(savedShip);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Ship> updateShip(@PathVariable Long id, @RequestBody Ship shipDetails) {
        Optional<Ship> ship = shipService.findById(id);
        if (ship.isPresent()) {
            Ship existingShip = ship.get();
            existingShip.setShipNumber(shipDetails.getShipNumber());
            existingShip.setShipName(shipDetails.getShipName());
            existingShip.setImoNumber(shipDetails.getImoNumber());
            existingShip.setCallSign(shipDetails.getCallSign());
            existingShip.setShipType(shipDetails.getShipType());
            existingShip.setTonnage(shipDetails.getTonnage());
            existingShip.setLength(shipDetails.getLength());
            existingShip.setWidth(shipDetails.getWidth());
            existingShip.setDraft(shipDetails.getDraft());
            existingShip.setFlag(shipDetails.getFlag());
            existingShip.setHomePort(shipDetails.getHomePort());
            existingShip.setBuildDate(shipDetails.getBuildDate());
            existingShip.setShippingCompany(shipDetails.getShippingCompany());
            existingShip.setStatus(shipDetails.getStatus());
            existingShip.setDescription(shipDetails.getDescription());

            Ship updatedShip = shipService.save(existingShip);
            return ResponseEntity.ok(updatedShip);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteShip(@PathVariable Long id) {
        Optional<Ship> ship = shipService.findById(id);
        if (ship.isPresent()) {
            shipService.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}