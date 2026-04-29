package com.ship.management.repository;

import com.ship.management.entity.InventoryTransaction;
import com.ship.management.entity.MaintenancePlan;
import com.ship.management.entity.Ship;
import com.ship.management.entity.SparePartInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long>, JpaSpecificationExecutor<InventoryTransaction> {

    Optional<InventoryTransaction> findByTransactionNumber(String transactionNumber);

    List<InventoryTransaction> findBySparePartOrderByTransactionTimeDesc(SparePartInventory sparePart);

    List<InventoryTransaction> findByShipOrderByTransactionTimeDesc(Ship ship);

    List<InventoryTransaction> findByTransactionTypeOrderByTransactionTimeDesc(String transactionType);

    List<InventoryTransaction> findBySparePartAndTransactionTimeBetweenOrderByTransactionTimeDesc(
            SparePartInventory sparePart, LocalDateTime startTime, LocalDateTime endTime);

    List<InventoryTransaction> findByMaintenancePlanOrderByTransactionTimeDesc(MaintenancePlan maintenancePlan);

    List<InventoryTransaction> findByTransactionTypeInOrderByTransactionTimeDesc(List<String> transactionTypes);
}