package com.ship.management.repository;

import com.ship.management.entity.WeatherAlertNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WeatherAlertNotificationRepository extends JpaRepository<WeatherAlertNotification, Long>, JpaSpecificationExecutor<WeatherAlertNotification> {
    List<WeatherAlertNotification> findByShipIdOrderByAlertTimeDesc(Long shipId);
    Page<WeatherAlertNotification> findByShipIdOrderByAlertTimeDesc(Long shipId, Pageable pageable);
    List<WeatherAlertNotification> findByStatusOrderByAlertTimeDesc(String status);
    List<WeatherAlertNotification> findByShipIdAndStatusOrderByAlertTimeDesc(Long shipId, String status);
    List<WeatherAlertNotification> findByAlertLevelOrderByAlertTimeDesc(String alertLevel);
    List<WeatherAlertNotification> findByAlertTimeBetweenOrderByAlertTimeDesc(LocalDateTime startTime, LocalDateTime endTime);
    List<WeatherAlertNotification> findByNotifyStatusOrderByAlertTimeDesc(String notifyStatus);
    WeatherAlertNotification findByNotificationNumber(String notificationNumber);
}
