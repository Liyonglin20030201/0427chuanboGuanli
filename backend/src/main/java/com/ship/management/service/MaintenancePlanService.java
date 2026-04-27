package com.ship.management.service;

import com.ship.management.entity.MaintenancePlan;
import com.ship.management.entity.Ship;
import com.ship.management.repository.MaintenancePlanRepository;
import com.ship.management.repository.ShipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MaintenancePlanService {

    @Autowired
    private MaintenancePlanRepository maintenancePlanRepository;

    @Autowired
    private ShipRepository shipRepository;

    public List<MaintenancePlan> findByShipId(Long shipId) {
        return maintenancePlanRepository.findByShipId(shipId);
    }

    public List<MaintenancePlan> findByStatus(String status) {
        return maintenancePlanRepository.findByStatus(status);
    }

    public Optional<MaintenancePlan> findById(Long id) {
        return maintenancePlanRepository.findById(id);
    }

    public List<MaintenancePlan> findUpcomingPlans(int days) {
        LocalDate warningDate = LocalDate.now().plusDays(days);
        return maintenancePlanRepository.findUpcomingPlans(warningDate);
    }

    @Transactional
    public MaintenancePlan save(MaintenancePlan plan, Long shipId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        plan.setShip(ship);
        
        updateNextMaintenanceDate(plan);
        
        return maintenancePlanRepository.save(plan);
    }

    @Transactional
    public MaintenancePlan update(Long id, MaintenancePlan planDetails) {
        MaintenancePlan plan = maintenancePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("维修保养计划不存在"));

        plan.setPlanNumber(planDetails.getPlanNumber());
        plan.setPlanName(planDetails.getPlanName());
        plan.setEquipmentName(planDetails.getEquipmentName());
        plan.setEquipmentLocation(planDetails.getEquipmentLocation());
        plan.setMaintenanceType(planDetails.getMaintenanceType());
        plan.setMaintenanceDescription(planDetails.getMaintenanceDescription());
        plan.setPlanDate(planDetails.getPlanDate());
        plan.setActualDate(planDetails.getActualDate());
        plan.setFrequency(planDetails.getFrequency());
        plan.setCycleDays(planDetails.getCycleDays());
        plan.setResponsiblePerson(planDetails.getResponsiblePerson());
        plan.setStatus(planDetails.getStatus());
        plan.setResult(planDetails.getResult());
        plan.setDescription(planDetails.getDescription());
        
        updateNextMaintenanceDate(plan);
        
        return maintenancePlanRepository.save(plan);
    }

    @Transactional
    public MaintenancePlan completePlan(Long id, String result) {
        MaintenancePlan plan = maintenancePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("维修保养计划不存在"));

        plan.setStatus("COMPLETED");
        plan.setActualDate(LocalDate.now());
        plan.setResult(result);
        
        updateNextMaintenanceDate(plan);
        
        return maintenancePlanRepository.save(plan);
    }

    @Transactional
    public void deleteById(Long id) {
        maintenancePlanRepository.deleteById(id);
    }

    private void updateNextMaintenanceDate(MaintenancePlan plan) {
        if (plan.getCycleDays() != null && plan.getCycleDays() > 0) {
            LocalDate baseDate = plan.getActualDate() != null ? plan.getActualDate() : plan.getPlanDate();
            if (baseDate != null) {
                plan.setNextMaintenanceDate(baseDate.plusDays(plan.getCycleDays()));
            }
        }
    }
}