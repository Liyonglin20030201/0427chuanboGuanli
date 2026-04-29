package com.ship.management.repository;

import com.ship.management.entity.DefectRectificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DefectRectificationLogRepository extends JpaRepository<DefectRectificationLog, Long> {
    List<DefectRectificationLog> findByDefectIdOrderByLogDateDesc(Long defectId);
    
    List<DefectRectificationLog> findByDefectIdOrderByCreatedAtDesc(Long defectId);
}
