package com.ship.management.repository;

import com.ship.management.entity.VoyageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoyageLogRepository extends JpaRepository<VoyageLog, Long>, JpaSpecificationExecutor<VoyageLog> {
    List<VoyageLog> findByShipIdOrderByCreatedAtDesc(Long shipId);
    List<VoyageLog> findByVoyageNumber(String voyageNumber);
}