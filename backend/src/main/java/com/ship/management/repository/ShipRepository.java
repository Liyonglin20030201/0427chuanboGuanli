package com.ship.management.repository;

import com.ship.management.entity.Ship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipRepository extends JpaRepository<Ship, Long>, JpaSpecificationExecutor<Ship> {
    Optional<Ship> findByShipNumber(String shipNumber);
    List<Ship> findByStatus(String status);
    Boolean existsByShipNumber(String shipNumber);
}