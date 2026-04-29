package com.ship.management.service;

import com.ship.management.entity.Ship;
import com.ship.management.entity.ShipStatus;
import com.ship.management.entity.ShipStatusHistory;
import com.ship.management.repository.ShipRepository;
import com.ship.management.repository.ShipStatusHistoryRepository;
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
    private ShipStatusHistoryRepository shipStatusHistoryRepository;

    @Autowired
    private ShipRepository shipRepository;

    public Optional<ShipStatus> findByShipId(Long shipId) {
        return shipStatusRepository.findByShipId(shipId);
    }

    public List<ShipStatus> findAll() {
        return shipStatusRepository.findAll();
    }

    public List<ShipStatusHistory> findHistoryByShipId(Long shipId) {
        return shipStatusHistoryRepository.findByShipIdOrderByRecordTimeDesc(shipId);
    }

    public List<ShipStatusHistory> findHistoryByShipIdAndTimeRange(Long shipId, LocalDateTime startTime, LocalDateTime endTime) {
        return shipStatusHistoryRepository.findByShipIdAndRecordTimeBetweenOrderByRecordTimeAsc(shipId, startTime, endTime);
    }

    public List<ShipStatusHistory> findHistoryByVoyagePlanId(Long voyagePlanId) {
        return shipStatusHistoryRepository.findByVoyagePlanIdOrderByRecordTimeAsc(voyagePlanId);
    }

    @Transactional
    public ShipStatus updateStatus(Long shipId, ShipStatus statusDetails) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));

        ShipStatus status = shipStatusRepository.findByShipId(shipId)
                .orElseGet(() -> {
                    ShipStatus newStatus = new ShipStatus();
                    newStatus.setShip(ship);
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

        ShipStatus savedStatus = shipStatusRepository.save(status);

        saveHistory(savedStatus, ship);

        return savedStatus;
    }

    @Transactional
    public void saveHistory(ShipStatus status, Ship ship) {
        ShipStatusHistory history = new ShipStatusHistory();
        history.setShip(ship);
        history.setLatitude(status.getLatitude());
        history.setLongitude(status.getLongitude());
        history.setLocation(status.getLocation());
        history.setSpeed(status.getSpeed());
        history.setDraft(status.getDraft());
        history.setHeading(status.getHeading());
        history.setStatus(status.getStatus());
        history.setWeather(status.getWeather());
        history.setSeaCondition(status.getSeaCondition());
        history.setRecordTime(status.getLastUpdateTime() != null ? status.getLastUpdateTime() : LocalDateTime.now());
        shipStatusHistoryRepository.save(history);
    }
}