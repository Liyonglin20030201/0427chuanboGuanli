package com.ship.management.repository;

import com.ship.management.entity.InspectionDefect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InspectionDefectRepository extends JpaRepository<InspectionDefect, Long> {
    List<InspectionDefect> findByInspectionIdOrderByDefectSeverityAsc(Long inspectionId);
    
    List<InspectionDefect> findByShipIdOrderByRectificationDeadlineAsc(Long shipId);
    
    List<InspectionDefect> findByShipIdAndStatusOrderByRectificationDeadlineAsc(Long shipId, String status);
    
    List<InspectionDefect> findByStatusOrderByRectificationDeadlineAsc(String status);
    
    List<InspectionDefect> findByAssignedToIdOrderByRectificationDeadlineAsc(Long assignedToId);
    
    List<InspectionDefect> findByRectificationDeadlineBetweenOrderByRectificationDeadlineAsc(LocalDate startDate, LocalDate endDate);
    
    List<InspectionDefect> findByDefectSeverityOrderByRectificationDeadlineAsc(String severity);
    
    List<InspectionDefect> findByIsOverdueTrueOrderByRectificationDeadlineAsc();
    
    List<InspectionDefect> findByShipIdAndIsOverdueTrueOrderByRectificationDeadlineAsc(Long shipId);
    
    InspectionDefect findByDefectCode(String defectCode);
    
    @Query("SELECT d FROM InspectionDefect d WHERE d.rectificationDeadline BETWEEN :today AND :deadline AND d.status NOT IN ('COMPLETED', 'VERIFIED') ORDER BY d.rectificationDeadline")
    List<InspectionDefect> findUpcomingDeadlines(@Param("today") LocalDate today, @Param("deadline") LocalDate deadline);
    
    @Query("SELECT d FROM InspectionDefect d WHERE d.rectificationDeadline < :today AND d.status NOT IN ('COMPLETED', 'VERIFIED') ORDER BY d.rectificationDeadline")
    List<InspectionDefect> findOverdueDefects(@Param("today") LocalDate today);
    
    @Query("SELECT COUNT(d) FROM InspectionDefect d WHERE d.ship.id = :shipId AND d.status = :status")
    long countByShipIdAndStatus(@Param("shipId") Long shipId, @Param("status") String status);
    
    @Query("SELECT COUNT(d) FROM InspectionDefect d WHERE d.ship.id = :shipId AND d.isOverdue = true AND d.status NOT IN ('COMPLETED', 'VERIFIED')")
    long countOverdueByShipId(@Param("shipId") Long shipId);
    
    @Query("SELECT COUNT(d) FROM InspectionDefect d WHERE d.defectSeverity = :severity AND d.status NOT IN ('COMPLETED', 'VERIFIED')")
    long countBySeverity(@Param("severity") String severity);
    
    @Query("SELECT d FROM InspectionDefect d WHERE d.inspection.id = :inspectionId AND d.status NOT IN ('COMPLETED', 'VERIFIED')")
    List<InspectionDefect> findOpenDefectsByInspectionId(@Param("inspectionId") Long inspectionId);
}
