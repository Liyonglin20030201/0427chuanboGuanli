package com.ship.management.service;

import com.ship.management.entity.*;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MaintenancePlanService {

    @Autowired
    private MaintenancePlanRepository maintenancePlanRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private MaintenancePlanSparePartRepository planSparePartRepository;

    @Autowired
    private SparePartInventoryRepository sparePartInventoryRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Autowired
    private SparePartUsageRepository sparePartUsageRepository;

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

        List<MaintenancePlanSparePart> spareParts = planSparePartRepository.findByMaintenancePlanOrderByIdAsc(plan);

        StringBuilder insufficientSpareParts = new StringBuilder();
        for (MaintenancePlanSparePart planSparePart : spareParts) {
            SparePartInventory sparePart = planSparePart.getSparePart();
            BigDecimal required = planSparePart.getRequiredQuantity();
            BigDecimal available = sparePart.getAvailableQuantity();

            if (available == null) {
                available = BigDecimal.ZERO;
            }

            if (available.compareTo(required) < 0) {
                if (insufficientSpareParts.length() > 0) {
                    insufficientSpareParts.append("、");
                }
                insufficientSpareParts.append(sparePart.getPartName())
                        .append("(需要:").append(required)
                        .append(", 可用:").append(available).append(")");
            }
        }

        if (insufficientSpareParts.length() > 0) {
            throw new RuntimeException("备件不足，无法完工。缺少: " + insufficientSpareParts.toString());
        }

        for (MaintenancePlanSparePart planSparePart : spareParts) {
            SparePartInventory sparePart = planSparePart.getSparePart();
            BigDecimal required = planSparePart.getRequiredQuantity();

            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setTransactionType("OUT");
            transaction.setSparePart(sparePart);
            transaction.setQuantity(required);
            transaction.setPreviousBalance(sparePart.getCurrentQuantity());
            transaction.setTransactionTime(LocalDateTime.now());
            transaction.setStatus("COMPLETED");
            transaction.setDescription("维修保养计划出库: " + plan.getPlanName());
            transaction.setMaintenancePlan(plan);
            transaction.setTransactionNumber(generateTransactionNumber());

            BigDecimal newQuantity = sparePart.getCurrentQuantity().subtract(required);
            sparePart.setCurrentQuantity(newQuantity);
            sparePart.setAvailableQuantity(newQuantity.subtract(sparePart.getReservedQuantity()));
            sparePart.setLastIssuedDate(LocalDateTime.now());

            BigDecimal available = sparePart.getAvailableQuantity();
            BigDecimal minimum = sparePart.getMinimumStock();
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                sparePart.setAlertLevel("CRITICAL");
            } else if (minimum != null && available.compareTo(minimum) < 0) {
                sparePart.setAlertLevel("WARNING");
            } else {
                sparePart.setAlertLevel("NORMAL");
            }

            transaction.setCurrentBalance(newQuantity);
            inventoryTransactionRepository.save(transaction);

            sparePartInventoryRepository.save(sparePart);

            SparePartUsage usage = new SparePartUsage();
            usage.setSparePart(sparePart);
            usage.setQuantity(required);
            usage.setUsageTime(LocalDateTime.now());
            usage.setStatus("INSTALLED");
            usage.setShip(plan.getShip());
            usage.setMaintenancePlan(plan);
            usage.setUsageNumber(generateUsageNumber());
            sparePartUsageRepository.save(usage);

            planSparePart.setStatus("USED");
            planSparePart.setActualUsedQuantity(required);
            planSparePartRepository.save(planSparePart);
        }

        plan.setStatus("COMPLETED");
        plan.setActualDate(LocalDate.now());
        plan.setResult(result);
        
        updateNextMaintenanceDate(plan);
        
        return maintenancePlanRepository.save(plan);
    }

    private String generateTransactionNumber() {
        return "OUT-" + System.currentTimeMillis();
    }

    private String generateUsageNumber() {
        return "USG-" + System.currentTimeMillis();
    }

    @Transactional
    public MaintenancePlan addSparePartToPlan(Long planId, Long sparePartId, BigDecimal requiredQuantity, String description) {
        MaintenancePlan plan = maintenancePlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("维修保养计划不存在"));

        SparePartInventory sparePart = sparePartInventoryRepository.findById(sparePartId)
                .orElseThrow(() -> new RuntimeException("备件不存在"));

        Optional<MaintenancePlanSparePart> existing = planSparePartRepository.findByMaintenancePlanAndSparePart(plan, sparePart);
        if (existing.isPresent()) {
            existing.get().setRequiredQuantity(requiredQuantity);
            existing.get().setDescription(description);
            planSparePartRepository.save(existing.get());
        } else {
            MaintenancePlanSparePart newItem = new MaintenancePlanSparePart();
            newItem.setMaintenancePlan(plan);
            newItem.setSparePart(sparePart);
            newItem.setRequiredQuantity(requiredQuantity);
            newItem.setStatus("PENDING");
            newItem.setDescription(description);
            planSparePartRepository.save(newItem);
        }

        return plan;
    }

    @Transactional
    public MaintenancePlan removeSparePartFromPlan(Long planId, Long itemId) {
        MaintenancePlan plan = maintenancePlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("维修保养计划不存在"));

        MaintenancePlanSparePart item = planSparePartRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("备件项不存在"));

        if (!item.getMaintenancePlan().getId().equals(planId)) {
            throw new RuntimeException("备件项不属于该计划");
        }

        planSparePartRepository.delete(item);
        return plan;
    }

    @Transactional
    public MaintenancePlan updateSparePartQuantity(Long planId, Long itemId, BigDecimal newQuantity) {
        MaintenancePlan plan = maintenancePlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("维修保养计划不存在"));

        MaintenancePlanSparePart item = planSparePartRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("备件项不存在"));

        if (!item.getMaintenancePlan().getId().equals(planId)) {
            throw new RuntimeException("备件项不属于该计划");
        }

        item.setRequiredQuantity(newQuantity);
        planSparePartRepository.save(item);
        return plan;
    }

    public List<MaintenancePlanSparePart> getSparePartsByPlanId(Long planId) {
        return planSparePartRepository.findByMaintenancePlanIdOrderByIdAsc(planId);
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