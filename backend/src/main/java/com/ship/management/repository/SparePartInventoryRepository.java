package com.ship.management.repository;

import com.ship.management.entity.Ship;
import com.ship.management.entity.SparePartCategory;
import com.ship.management.entity.SparePartInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SparePartInventoryRepository extends JpaRepository<SparePartInventory, Long>, JpaSpecificationExecutor<SparePartInventory> {

    Optional<SparePartInventory> findByPartCode(String partCode);

    List<SparePartInventory> findByShipOrderByPartNameAsc(Ship ship);

    List<SparePartInventory> findByCategoryOrderByPartNameAsc(SparePartCategory category);

    List<SparePartInventory> findByAlertLevelInOrderByAlertLevelDesc(List<String> alertLevels);

    @Query("SELECT s FROM SparePartInventory s WHERE s.availableQuantity < s.minimumStock OR s.availableQuantity = 0")
    List<SparePartInventory> findLowStockItems();

    @Query("SELECT s FROM SparePartInventory s WHERE s.availableQuantity <= :criticalThreshold")
    List<SparePartInventory> findCriticalStockItems(@Param("criticalThreshold") BigDecimal criticalThreshold);

    List<SparePartInventory> findByStatusOrderByPartNameAsc(String status);

    Boolean existsByPartCode(String partCode);

    List<SparePartInventory> findByPartNameContainingOrPartCodeContainingOrderByPartNameAsc(String partName, String partCode);
}