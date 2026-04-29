package com.ship.management.repository;

import com.ship.management.entity.FuelRefuel;
import com.ship.management.entity.Ship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FuelRefuelRepository extends JpaRepository<FuelRefuel, Long>, JpaSpecificationExecutor<FuelRefuel> {

    Optional<FuelRefuel> findByRefuelNumber(String refuelNumber);

    List<FuelRefuel> findByShipOrderByRefuelTimeDesc(Ship ship);

    List<FuelRefuel> findByShipAndRefuelTimeBetweenOrderByRefuelTimeDesc(Ship ship, LocalDateTime startTime, LocalDateTime endTime);

    List<FuelRefuel> findByFuelType(String fuelType);

    List<FuelRefuel> findBySupplier(String supplier);
}