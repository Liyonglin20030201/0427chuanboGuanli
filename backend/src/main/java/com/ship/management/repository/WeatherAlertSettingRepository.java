package com.ship.management.repository;

import com.ship.management.entity.WeatherAlertSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WeatherAlertSettingRepository extends JpaRepository<WeatherAlertSetting, Long>, JpaSpecificationExecutor<WeatherAlertSetting> {
    List<WeatherAlertSetting> findByShipIdOrderByCreatedAtDesc(Long shipId);
    List<WeatherAlertSetting> findByEnabledTrueOrderByCreatedAtDesc();
    List<WeatherAlertSetting> findByShipIdAndEnabledTrueOrderByCreatedAtDesc(Long shipId);
}
