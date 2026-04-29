package com.ship.management.repository;

import com.ship.management.entity.VoyagePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoyagePlanRepository extends JpaRepository<VoyagePlan, Long>, JpaSpecificationExecutor<VoyagePlan> {
    List<VoyagePlan> findByShipIdOrderByCreatedAtDesc(Long shipId);
    List<VoyagePlan> findByStatusOrderByCreatedAtDesc(String status);
    List<VoyagePlan> findByShipIdAndStatusOrderByCreatedAtDesc(Long shipId, String status);
    VoyagePlan findByVoyageNumber(String voyageNumber);
}
