package com.ship.management.repository;

import com.ship.management.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByIsReadFalseOrderByCreatedAtDesc();
    
    List<NotificationLog> findByShipIdOrderByCreatedAtDesc(Long shipId);
    
    List<NotificationLog> findByRelatedTypeAndRelatedId(String relatedType, Long relatedId);
    
    List<NotificationLog> findByNotificationTypeOrderByCreatedAtDesc(String notificationType);
    
    List<NotificationLog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
    
    long countByIsReadFalse();
    
    long countByNotificationType(String notificationType);
}
