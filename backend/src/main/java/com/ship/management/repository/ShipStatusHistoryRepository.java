package com.ship.management.repository;

import com.ship.management.entity.ShipStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShipStatusHistoryRepository extends JpaRepository<ShipStatusHistory, Long> {
    List<ShipStatusHistory> findByShipIdOrderByRecordTimeDesc(Long shipId);
    List<ShipStatusHistory> findByShipIdAndRecordTimeBetweenOrderByRecordTimeAsc(Long shipId, LocalDateTime startTime, LocalDateTime endTime);
    List<ShipStatusHistory> findByVoyagePlanIdOrderByRecordTimeAsc(Long voyagePlanId);
}
