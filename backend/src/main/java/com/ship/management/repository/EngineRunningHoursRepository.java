package com.ship.management.repository;

import com.ship.management.entity.EngineRunningHours;
import com.ship.management.entity.Ship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EngineRunningHoursRepository extends JpaRepository<EngineRunningHours, Long>, JpaSpecificationExecutor<EngineRunningHours> {

    Optional<EngineRunningHours> findByRecordNumber(String recordNumber);

    List<EngineRunningHours> findByShipOrderByRecordTimeDesc(Ship ship);

    List<EngineRunningHours> findByShipAndEngineTypeOrderByRecordTimeDesc(Ship ship, String engineType);

    List<EngineRunningHours> findByShipAndRecordTimeBetweenOrderByRecordTimeDesc(Ship ship, LocalDateTime startTime, LocalDateTime endTime);

    Optional<EngineRunningHours> findTopByShipAndEngineTypeOrderByRecordTimeDesc(Ship ship, String engineType);
}