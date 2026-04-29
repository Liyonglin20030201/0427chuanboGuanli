package com.ship.management.repository;

import com.ship.management.entity.DefectAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DefectAttachmentRepository extends JpaRepository<DefectAttachment, Long> {
    List<DefectAttachment> findByDefectIdOrderByCreatedAtDesc(Long defectId);
    
    List<DefectAttachment> findByDefectIdAndAttachmentTypeOrderByCreatedAtDesc(Long defectId, String attachmentType);
}
