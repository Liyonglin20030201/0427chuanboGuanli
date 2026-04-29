package com.ship.management.repository;

import com.ship.management.entity.InventoryCheckRecord;
import com.ship.management.entity.Ship;
import com.ship.management.entity.SparePartInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryCheckRecordRepository extends JpaRepository<InventoryCheckRecord, Long>, JpaSpecificationExecutor<InventoryCheckRecord> {

    Optional<InventoryCheckRecord> findByCheckNumber(String checkNumber);

    List<InventoryCheckRecord> findBySparePartOrderByCheckTimeDesc(SparePartInventory sparePart);

    List<InventoryCheckRecord> findByShipOrderByCheckTimeDesc(Ship ship);

    List<InventoryCheckRecord> findByStatusOrderByCheckTimeDesc(String status);

    List<InventoryCheckRecord> findBySparePartAndCheckTimeBetweenOrderByCheckTimeDesc(
            SparePartInventory sparePart, LocalDateTime startTime, LocalDateTime endTime);
}