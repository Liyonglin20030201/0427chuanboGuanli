package com.ship.management.repository;

import com.ship.management.entity.MaintenancePlan;
import com.ship.management.entity.MaintenancePlanSparePart;
import com.ship.management.entity.SparePartInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenancePlanSparePartRepository extends JpaRepository<MaintenancePlanSparePart, Long>, JpaSpecificationExecutor<MaintenancePlanSparePart> {

    List<MaintenancePlanSparePart> findByMaintenancePlanOrderByIdAsc(MaintenancePlan plan);

    List<MaintenancePlanSparePart> findByMaintenancePlanIdOrderByIdAsc(Long planId);

    List<MaintenancePlanSparePart> findBySparePartOrderByIdAsc(SparePartInventory sparePart);

    Optional<MaintenancePlanSparePart> findByMaintenancePlanAndSparePart(MaintenancePlan plan, SparePartInventory sparePart);

    void deleteByMaintenancePlanId(Long planId);
}