package com.ship.management.service;

import com.ship.management.entity.Ship;
import com.ship.management.entity.VoyageLog;
import com.ship.management.repository.ShipRepository;
import com.ship.management.repository.VoyageLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VoyageLogService {

    @Autowired
    private VoyageLogRepository voyageLogRepository;

    @Autowired
    private ShipRepository shipRepository;

    public Page<VoyageLog> findAll(Pageable pageable) {
        return voyageLogRepository.findAll(pageable);
    }

    public List<VoyageLog> findByShipId(Long shipId) {
        return voyageLogRepository.findByShipIdOrderByCreatedAtDesc(shipId);
    }

    public Optional<VoyageLog> findById(Long id) {
        return voyageLogRepository.findById(id);
    }

    @Transactional
    public VoyageLog save(VoyageLog voyageLog, Long shipId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        voyageLog.setShip(ship);
        return voyageLogRepository.save(voyageLog);
    }

    @Transactional
    public VoyageLog update(Long id, VoyageLog logDetails) {
        VoyageLog log = voyageLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("航行日志不存在"));

        log.setVoyageNumber(logDetails.getVoyageNumber());
        log.setVoyageType(logDetails.getVoyageType());
        log.setDepartureTime(logDetails.getDepartureTime());
        log.setDeparturePort(logDetails.getDeparturePort());
        log.setArrivalTime(logDetails.getArrivalTime());
        log.setArrivalPort(logDetails.getArrivalPort());
        log.setCargoType(logDetails.getCargoType());
        log.setCargoWeight(logDetails.getCargoWeight());
        log.setCargoDescription(logDetails.getCargoDescription());
        log.setEventType(logDetails.getEventType());
        log.setEventDescription(logDetails.getEventDescription());
        log.setEventTime(logDetails.getEventTime());
        log.setRecordedBy(logDetails.getRecordedBy());
        log.setStatus(logDetails.getStatus());
        log.setDescription(logDetails.getDescription());

        return voyageLogRepository.save(log);
    }

    @Transactional
    public void deleteById(Long id) {
        voyageLogRepository.deleteById(id);
    }
}