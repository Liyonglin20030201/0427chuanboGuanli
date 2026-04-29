package com.ship.management.service;

import com.ship.management.entity.Ship;
import com.ship.management.entity.ShipStatus;
import com.ship.management.repository.ShipRepository;
import com.ship.management.repository.ShipStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ShipStatusService {

    @Autowired
    private ShipStatusRepository shipStatusRepository;

    @Autowired
    private ShipRepository shipRepository;

    public Optional<ShipStatus> findByShipId(Long shipId) {
        return shipStatusRepository.findByShipId(shipId);
    }

    public List<ShipStatus> findAll() {
        return shipStatusRepository.findAll();
    }

    @Transactional
    public ShipStatus updateStatus(Long shipId, ShipStatus statusDetails) {
        ShipStatus status = shipStatusRepository.findByShipId(shipId)
                .orElseGet(() -> {
                    Ship newStatusShip = shipRepository.findById(shipId)
                            .orElseThrow(() -> new RuntimeException("船舶不存在"));
                    ShipStatus newStatus = new ShipStatus();
                    newStatus.setShip(newStatusShip);
                    return newStatus;
                });

        status.setLatitude(statusDetails.getLatitude());
        status.setLongitude(statusDetails.getLongitude());
        status.setLocation(statusDetails.getLocation());
        status.setSpeed(statusDetails.getSpeed());
        status.setDraft(statusDetails.getDraft());
        status.setHeading(statusDetails.getHeading());
        status.setStatus(statusDetails.getStatus());
        status.setWeather(statusDetails.getWeather());
        status.setSeaCondition(statusDetails.getSeaCondition());
        status.setLastUpdateTime(LocalDateTime.now());

        return shipStatusRepository.save(status);
    }
}