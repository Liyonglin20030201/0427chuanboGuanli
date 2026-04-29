package com.ship.management.repository;

import com.ship.management.entity.WeatherData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WeatherDataRepository extends JpaRepository<WeatherData, Long>, JpaSpecificationExecutor<WeatherData> {
    List<WeatherData> findByShipIdOrderByObservationTimeDesc(Long shipId);
    Page<WeatherData> findByShipIdOrderByObservationTimeDesc(Long shipId, Pageable pageable);
    List<WeatherData> findByObservationTimeBetweenOrderByObservationTimeDesc(LocalDateTime startTime, LocalDateTime endTime);
    List<WeatherData> findByShipIdAndObservationTimeBetweenOrderByObservationTimeDesc(Long shipId, LocalDateTime startTime, LocalDateTime endTime);
    List<WeatherData> findByTyphoonNameIsNotNullOrderByObservationTimeDesc();
    List<WeatherData> findByAlertLevelOrderByObservationTimeDesc(String alertLevel);
}
