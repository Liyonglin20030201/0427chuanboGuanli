package com.ship.management.repository;

import com.ship.management.entity.MaintenancePlan;
import com.ship.management.entity.Ship;
import com.ship.management.entity.SparePartInventory;
import com.ship.management.entity.SparePartUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SparePartUsageRepository extends JpaRepository<SparePartUsage, Long>, JpaSpecificationExecutor<SparePartUsage> {

    Optional<SparePartUsage> findByUsageNumber(String usageNumber);

    List<SparePartUsage> findBySparePartOrderByUsageTimeDesc(SparePartInventory sparePart);

    List<SparePartUsage> findByShipOrderByUsageTimeDesc(Ship ship);

    List<SparePartUsage> findByMaintenancePlanOrderByUsageTimeDesc(MaintenancePlan maintenancePlan);

    List<SparePartUsage> findBySparePartAndStatusOrderByUsageTimeDesc(SparePartInventory sparePart, String status);

    List<SparePartUsage> findBySparePartAndUsageTimeBetweenOrderByUsageTimeDesc(
            SparePartInventory sparePart, LocalDateTime startTime, LocalDateTime endTime);

    List<SparePartUsage> findByReplacementPartOrderByRemovalDateDesc(SparePartInventory replacementPart);
}