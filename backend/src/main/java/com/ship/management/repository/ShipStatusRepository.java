package com.ship.management.repository;

import com.ship.management.entity.ShipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShipStatusRepository extends JpaRepository<ShipStatus, Long> {
    Optional<ShipStatus> findByShipId(Long shipId);
    Boolean existsByShipId(Long shipId);
}