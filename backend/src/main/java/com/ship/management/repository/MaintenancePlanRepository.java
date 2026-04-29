package com.ship.management.repository;

import com.ship.management.entity.MaintenancePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MaintenancePlanRepository extends JpaRepository<MaintenancePlan, Long> {
    List<MaintenancePlan> findByShipId(Long shipId);
    List<MaintenancePlan> findByStatus(String status);
    
    @Query("SELECT m FROM MaintenancePlan m WHERE m.planDate <= :warningDate AND m.status = 'PENDING' ORDER BY m.planDate ASC")
    List<MaintenancePlan> findUpcomingPlans(LocalDate warningDate);
    
    List<MaintenancePlan> findByShipIdAndStatus(Long shipId, String status);
}