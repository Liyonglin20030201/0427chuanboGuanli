package com.ship.management.service;

import com.ship.management.entity.Ship;
import com.ship.management.entity.ShipStatus;
import com.ship.management.repository.ShipRepository;
import com.ship.management.repository.ShipStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ShipService {

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private ShipStatusRepository shipStatusRepository;

    public Page<Ship> findAll(Pageable pageable) {
        return shipRepository.findAll(pageable);
    }

    public List<Ship> findAll() {
        return shipRepository.findAll();
    }

    public Optional<Ship> findById(Long id) {
        return shipRepository.findById(id);
    }

    public Optional<Ship> findByShipNumber(String shipNumber) {
        return shipRepository.findByShipNumber(shipNumber);
    }

    @Transactional
    public Ship save(Ship ship) {
        if (ship.getId() == null && shipRepository.existsByShipNumber(ship.getShipNumber())) {
            throw new RuntimeException("船舶编号已存在");
        }
        
        Ship savedShip = shipRepository.save(ship);
        
        if (!shipStatusRepository.existsByShipId(savedShip.getId())) {
            ShipStatus shipStatus = new ShipStatus();
            shipStatus.setShip(savedShip);
            shipStatusRepository.save(shipStatus);
        }
        
        return savedShip;
    }

    @Transactional
    public void deleteById(Long id) {
        shipRepository.deleteById(id);
    }

    public List<Ship> findByStatus(String status) {
        return shipRepository.findByStatus(status);
    }
}