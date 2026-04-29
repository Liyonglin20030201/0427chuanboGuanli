package com.ship.management.repository;

import com.ship.management.entity.EnergyEfficiencySetting;
import com.ship.management.entity.Ship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnergyEfficiencySettingRepository extends JpaRepository<EnergyEfficiencySetting, Long>, JpaSpecificationExecutor<EnergyEfficiencySetting> {

    Optional<EnergyEfficiencySetting> findByShip(Ship ship);

    List<EnergyEfficiencySetting> findBySettingType(String settingType);

    Optional<EnergyEfficiencySetting> findTopByShipIsNullOrderByIdDesc();
}