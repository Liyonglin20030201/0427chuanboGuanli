package com.ship.management.repository;

import com.ship.management.entity.SafetyInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SafetyInspectionRepository extends JpaRepository<SafetyInspection, Long> {
    List<SafetyInspection> findByShipIdOrderByInspectionDateDesc(Long shipId);
    
    List<SafetyInspection> findByInspectionTypeOrderByInspectionDateDesc(String inspectionType);
    
    List<SafetyInspection> findByStatusOrderByInspectionDateDesc(String status);
    
    List<SafetyInspection> findByShipIdAndStatusOrderByInspectionDateDesc(Long shipId, String status);
    
    List<SafetyInspection> findByInspectionDateBetweenOrderByInspectionDateDesc(LocalDate startDate, LocalDate endDate);
    
    List<SafetyInspection> findByShipIdAndInspectionDateBetweenOrderByInspectionDateDesc(Long shipId, LocalDate startDate, LocalDate endDate);
    
    SafetyInspection findByInspectionNumber(String inspectionNumber);
    
    @Query("SELECT i FROM SafetyInspection i WHERE i.nextInspectionDate BETWEEN :startDate AND :endDate ORDER BY i.nextInspectionDate")
    List<SafetyInspection> findUpcomingInspections(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT i FROM SafetyInspection i WHERE i.expiryDate BETWEEN :startDate AND :endDate ORDER BY i.expiryDate")
    List<SafetyInspection> findExpiringCertificates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(i) FROM SafetyInspection i WHERE i.ship.id = :shipId AND i.status = :status")
    long countByShipIdAndStatus(@Param("shipId") Long shipId, @Param("status") String status);
    
    @Query("SELECT COUNT(i) FROM SafetyInspection i WHERE i.inspectionType = :inspectionType")
    long countByInspectionType(@Param("inspectionType") String inspectionType);
}
