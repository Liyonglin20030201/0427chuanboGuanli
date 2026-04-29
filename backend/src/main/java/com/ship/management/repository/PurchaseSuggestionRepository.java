package com.ship.management.repository;

import com.ship.management.entity.MaintenancePlan;
import com.ship.management.entity.PurchaseSuggestion;
import com.ship.management.entity.Ship;
import com.ship.management.entity.SparePartInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseSuggestionRepository extends JpaRepository<PurchaseSuggestion, Long>, JpaSpecificationExecutor<PurchaseSuggestion> {

    Optional<PurchaseSuggestion> findBySuggestionNumber(String suggestionNumber);

    List<PurchaseSuggestion> findBySparePartOrderBySuggestTimeDesc(SparePartInventory sparePart);

    List<PurchaseSuggestion> findByShipOrderBySuggestTimeDesc(Ship ship);

    List<PurchaseSuggestion> findByStatusOrderBySuggestTimeDesc(String status);

    List<PurchaseSuggestion> findByUrgencyOrderBySuggestTimeDesc(String urgency);

    List<PurchaseSuggestion> findByMaintenancePlanOrderBySuggestTimeDesc(MaintenancePlan maintenancePlan);

    List<PurchaseSuggestion> findByStatusInOrderByUrgencyDescSuggestTimeDesc(List<String> statuses);

    List<PurchaseSuggestion> findBySparePartAndStatusOrderBySuggestTimeDesc(SparePartInventory sparePart, String status);
}