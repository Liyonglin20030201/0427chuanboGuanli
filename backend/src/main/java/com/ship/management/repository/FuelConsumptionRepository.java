package com.ship.management.repository;

import com.ship.management.entity.FuelConsumption;
import com.ship.management.entity.Ship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FuelConsumptionRepository extends JpaRepository<FuelConsumption, Long>, JpaSpecificationExecutor<FuelConsumption> {

    Optional<FuelConsumption> findByConsumptionNumber(String consumptionNumber);

    List<FuelConsumption> findByShipOrderByStartTimeDesc(Ship ship);

    List<FuelConsumption> findByShipAndStartTimeBetweenOrderByStartTimeDesc(Ship ship, LocalDateTime startTime, LocalDateTime endTime);

    List<FuelConsumption> findByShipAndStatusOrderByStartTimeDesc(Ship ship, String status);

    List<FuelConsumption> findByShipAndAlertLevelOrderByStartTimeDesc(Ship ship, String alertLevel);

    List<FuelConsumption> findByAlertLevelNotOrderByStartTimeDesc(String alertLevel);
}