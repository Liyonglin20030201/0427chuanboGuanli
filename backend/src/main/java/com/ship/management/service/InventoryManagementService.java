package com.ship.management.service;

import com.ship.management.entity.*;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class InventoryManagementService {

    @Autowired
    private SparePartCategoryRepository categoryRepository;

    @Autowired
    private SparePartInventoryRepository inventoryRepository;

    @Autowired
    private InventoryTransactionRepository transactionRepository;

    @Autowired
    private InventoryCheckRecordRepository checkRecordRepository;

    @Autowired
    private SparePartUsageRepository usageRepository;

    @Autowired
    private PurchaseSuggestionRepository purchaseSuggestionRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private MaintenancePlanRepository maintenancePlanRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public List<SparePartCategory> findAllCategories() {
        return categoryRepository.findByParentIsNullOrderBySortOrderAsc();
    }

    public Optional<SparePartCategory> findCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public SparePartCategory saveCategory(SparePartCategory category, Long parentId) {
        if (parentId != null) {
            SparePartCategory parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("父分类不存在"));
            category.setParent(parent);
        }

        if (category.getId() == null && categoryRepository.existsByCategoryCode(category.getCategoryCode())) {
            throw new RuntimeException("分类编码已存在");
        }

        if (category.getStatus() == null) {
            category.setStatus("ACTIVE");
        }

        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        SparePartCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        
        if (!category.getInventoryItems().isEmpty()) {
            throw new RuntimeException("该分类下还有备件，无法删除");
        }
        if (!category.getChildren().isEmpty()) {
            throw new RuntimeException("该分类下还有子分类，无法删除");
        }

        categoryRepository.deleteById(id);
    }

    public Page<SparePartInventory> findAllInventory(Pageable pageable) {
        return inventoryRepository.findAll(pageable);
    }

    public List<SparePartInventory> findAllInventoryByShipId(Long shipId) {
        return shipRepository.findById(shipId)
                .map(inventoryRepository::findByShipOrderByPartNameAsc)
                .orElse(Collections.emptyList());
    }

    public Optional<SparePartInventory> findInventoryById(Long id) {
        return inventoryRepository.findById(id);
    }

    @Transactional
    public SparePartInventory saveInventory(SparePartInventory inventory, Long categoryId, Long shipId) {
        if (categoryId != null) {
            SparePartCategory category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            inventory.setCategory(category);
        }

        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            inventory.setShip(ship);
        }

        if (inventory.getId() == null && inventoryRepository.existsByPartCode(inventory.getPartCode())) {
            throw new RuntimeException("备件编码已存在");
        }

        if (inventory.getCurrentQuantity() == null) {
            inventory.setCurrentQuantity(BigDecimal.ZERO);
        }
        if (inventory.getReservedQuantity() == null) {
            inventory.setReservedQuantity(BigDecimal.ZERO);
        }
        if (inventory.getAvailableQuantity() == null) {
            inventory.setAvailableQuantity(
                    inventory.getCurrentQuantity().subtract(inventory.getReservedQuantity()));
        }
        if (inventory.getStatus() == null) {
            inventory.setStatus("ACTIVE");
        }

        updateAlertLevel(inventory);

        return inventoryRepository.save(inventory);
    }

    private void updateAlertLevel(SparePartInventory inventory) {
        if (inventory.getMinimumStock() == null || inventory.getAvailableQuantity() == null) {
            inventory.setAlertLevel("NORMAL");
            return;
        }

        if (inventory.getAvailableQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            inventory.setAlertLevel("CRITICAL");
        } else if (inventory.getAvailableQuantity().compareTo(inventory.getMinimumStock()) < 0) {
            inventory.setAlertLevel("WARNING");
        } else {
            inventory.setAlertLevel("NORMAL");
        }
    }

    @Transactional
    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }

    public List<SparePartInventory> findLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }

    public List<SparePartInventory> searchInventory(String keyword) {
        return inventoryRepository.findByPartNameContainingOrPartCodeContainingOrderByPartNameAsc(keyword, keyword);
    }

    @Transactional
    public InventoryTransaction processStockIn(InventoryTransaction transaction, Long partId, Long shipId) {
        SparePartInventory inventory = inventoryRepository.findById(partId)
                .orElseThrow(() -> new RuntimeException("备件不存在"));

        transaction.setTransactionType("IN");
        transaction.setSparePart(inventory);
        transaction.setPreviousBalance(inventory.getCurrentQuantity());
        transaction.setTransactionNumber(generateTransactionNumber("IN"));

        if (transaction.getQuantity() == null || transaction.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("入库数量必须大于0");
        }

        BigDecimal newQuantity = inventory.getCurrentQuantity().add(transaction.getQuantity());
        inventory.setCurrentQuantity(newQuantity);
        inventory.setAvailableQuantity(newQuantity.subtract(inventory.getReservedQuantity()));
        inventory.setLastReceivedDate(LocalDateTime.now());
        updateAlertLevel(inventory);

        inventoryRepository.save(inventory);
        transaction.setCurrentBalance(newQuantity);

        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            transaction.setShip(ship);
        }

        return transactionRepository.save(transaction);
    }

    @Transactional
    public InventoryTransaction processStockOut(InventoryTransaction transaction, Long partId, 
                                                  Long shipId, Long maintenancePlanId) {
        SparePartInventory inventory = inventoryRepository.findById(partId)
                .orElseThrow(() -> new RuntimeException("备件不存在"));

        transaction.setTransactionType("OUT");
        transaction.setSparePart(inventory);
        transaction.setPreviousBalance(inventory.getCurrentQuantity());
        transaction.setTransactionNumber(generateTransactionNumber("OUT"));

        if (transaction.getQuantity() == null || transaction.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("出库数量必须大于0");
        }

        if (inventory.getAvailableQuantity().compareTo(transaction.getQuantity()) < 0) {
            throw new RuntimeException("库存不足，当前可用: " + inventory.getAvailableQuantity());
        }

        BigDecimal newQuantity = inventory.getCurrentQuantity().subtract(transaction.getQuantity());
        inventory.setCurrentQuantity(newQuantity);
        inventory.setAvailableQuantity(newQuantity.subtract(inventory.getReservedQuantity()));
        inventory.setLastIssuedDate(LocalDateTime.now());
        updateAlertLevel(inventory);

        if (maintenancePlanId != null) {
            MaintenancePlan plan = maintenancePlanRepository.findById(maintenancePlanId)
                    .orElse(null);
            transaction.setMaintenancePlan(plan);
        }

        inventoryRepository.save(inventory);
        transaction.setCurrentBalance(newQuantity);

        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            transaction.setShip(ship);
        }

        InventoryTransaction savedTransaction = transactionRepository.save(transaction);

        if (maintenancePlanId != null) {
            SparePartUsage usage = new SparePartUsage();
            usage.setSparePart(inventory);
            usage.setQuantity(transaction.getQuantity());
            usage.setUsageNumber(generateUsageNumber());
            usage.setStatus("INSTALLED");
            if (shipId != null) {
                Ship ship = shipRepository.getById(shipId);
                usage.setShip(ship);
            }
            if (maintenancePlanId != null) {
                MaintenancePlan plan = maintenancePlanRepository.getById(maintenancePlanId);
                usage.setMaintenancePlan(plan);
            }
            usageRepository.save(usage);
        }

        checkAndGeneratePurchaseSuggestion(inventory);

        return savedTransaction;
    }

    private void checkAndGeneratePurchaseSuggestion(SparePartInventory inventory) {
        if (inventory.getMinimumStock() == null) {
            return;
        }

        List<PurchaseSuggestion> existingSuggestions = purchaseSuggestionRepository
                .findBySparePartAndStatusOrderBySuggestTimeDesc(inventory, "PENDING");
        
        if (!existingSuggestions.isEmpty()) {
            return;
        }

        if (inventory.getAvailableQuantity().compareTo(inventory.getMinimumStock()) < 0) {
            PurchaseSuggestion suggestion = new PurchaseSuggestion();
            suggestion.setSparePart(inventory);
            suggestion.setSuggestionNumber(generateSuggestionNumber());
            suggestion.setSuggestedReason("库存低于最低库存阈值");
            
            BigDecimal suggestedQuantity;
            if (inventory.getMaximumStock() != null) {
                suggestedQuantity = inventory.getMaximumStock().subtract(inventory.getAvailableQuantity());
            } else {
                suggestedQuantity = inventory.getMinimumStock().multiply(new BigDecimal("2"));
            }
            suggestion.setSuggestedQuantity(suggestedQuantity);
            
            if (inventory.getUnitPrice() != null) {
                suggestion.setUnitPrice(inventory.getUnitPrice());
            }
            
            if (inventory.getAvailableQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                suggestion.setUrgency("URGENT");
            } else {
                suggestion.setUrgency("NORMAL");
            }
            
            suggestion.setStatus("PENDING");
            purchaseSuggestionRepository.save(suggestion);
        }
    }

    public Page<InventoryTransaction> findAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable);
    }

    public List<InventoryTransaction> findTransactionsByPartId(Long partId) {
        return inventoryRepository.findById(partId)
                .map(transactionRepository::findBySparePartOrderByTransactionTimeDesc)
                .orElse(Collections.emptyList());
    }

    public Optional<InventoryTransaction> findTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    public Page<PurchaseSuggestion> findAllPurchaseSuggestions(Pageable pageable) {
        return purchaseSuggestionRepository.findAll(pageable);
    }

    public List<PurchaseSuggestion> findPendingPurchaseSuggestions() {
        return purchaseSuggestionRepository.findByStatusOrderBySuggestTimeDesc("PENDING");
    }

    public Optional<PurchaseSuggestion> findPurchaseSuggestionById(Long id) {
        return purchaseSuggestionRepository.findById(id);
    }

    @Transactional
    public PurchaseSuggestion approvePurchaseSuggestion(Long id, String approvedBy) {
        PurchaseSuggestion suggestion = purchaseSuggestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("采购建议不存在"));
        
        if (!"PENDING".equals(suggestion.getStatus())) {
            throw new RuntimeException("该采购建议已处理");
        }
        
        suggestion.setStatus("APPROVED");
        suggestion.setApprovedBy(approvedBy);
        suggestion.setApprovedTime(LocalDateTime.now());
        
        return purchaseSuggestionRepository.save(suggestion);
    }

    @Transactional
    public PurchaseSuggestion rejectPurchaseSuggestion(Long id, String reason) {
        PurchaseSuggestion suggestion = purchaseSuggestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("采购建议不存在"));
        
        if (!"PENDING".equals(suggestion.getStatus())) {
            throw new RuntimeException("该采购建议已处理");
        }
        
        suggestion.setStatus("REJECTED");
        if (suggestion.getDescription() != null) {
            suggestion.setDescription(suggestion.getDescription() + " - 拒绝原因: " + reason);
        } else {
            suggestion.setDescription("拒绝原因: " + reason);
        }
        
        return purchaseSuggestionRepository.save(suggestion);
    }

    @Transactional
    public InventoryCheckRecord createCheckRecord(InventoryCheckRecord record, Long partId, Long shipId) {
        SparePartInventory inventory = inventoryRepository.findById(partId)
                .orElseThrow(() -> new RuntimeException("备件不存在"));
        
        record.setSparePart(inventory);
        record.setCheckNumber(generateCheckNumber());
        record.setSystemQuantity(inventory.getCurrentQuantity());
        
        if (record.getActualQuantity() == null) {
            record.setActualQuantity(inventory.getCurrentQuantity());
        }
        
        record.setDifference(record.getActualQuantity().subtract(record.getSystemQuantity()));
        record.setStatus("PENDING");
        
        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            record.setShip(ship);
        }
        
        return checkRecordRepository.save(record);
    }

    @Transactional
    public InventoryCheckRecord approveCheckRecord(Long id, String approvedBy) {
        InventoryCheckRecord record = checkRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("盘点记录不存在"));
        
        if (!"PENDING".equals(record.getStatus())) {
            throw new RuntimeException("该盘点记录已处理");
        }
        
        SparePartInventory inventory = record.getSparePart();
        if (record.getDifference() != null && 
            record.getDifference().compareTo(BigDecimal.ZERO) != 0) {
            InventoryTransaction adjTransaction = new InventoryTransaction();
            adjTransaction.setSparePart(inventory);
            adjTransaction.setTransactionNumber(generateTransactionNumber("ADJ"));
            adjTransaction.setTransactionType("ADJUSTMENT");
            adjTransaction.setPreviousBalance(inventory.getCurrentQuantity());
            adjTransaction.setQuantity(record.getDifference().abs());
            
            if (record.getDifference().compareTo(BigDecimal.ZERO) > 0) {
                adjTransaction.setDescription("盘点盈余: " + record.getDifferenceReason());
            } else {
                adjTransaction.setDescription("盘点亏损: " + record.getDifferenceReason());
            }
            
            BigDecimal newQuantity = inventory.getCurrentQuantity().add(record.getDifference());
            inventory.setCurrentQuantity(newQuantity);
            inventory.setAvailableQuantity(newQuantity.subtract(inventory.getReservedQuantity()));
            updateAlertLevel(inventory);
            inventoryRepository.save(inventory);
            
            adjTransaction.setCurrentBalance(newQuantity);
            transactionRepository.save(adjTransaction);
        }
        
        record.setStatus("APPROVED");
        record.setApprovedBy(approvedBy);
        record.setApprovedTime(LocalDateTime.now());
        
        return checkRecordRepository.save(record);
    }

    public List<SparePartUsage> findUsageHistoryByPartId(Long partId) {
        return inventoryRepository.findById(partId)
                .map(usageRepository::findBySparePartOrderByUsageTimeDesc)
                .orElse(Collections.emptyList());
    }

    public List<SparePartUsage> findUsageHistoryByShipId(Long shipId) {
        return shipRepository.findById(shipId)
                .map(usageRepository::findByShipOrderByUsageTimeDesc)
                .orElse(Collections.emptyList());
    }

    private String generateTransactionNumber(String type) {
        return type + "-" + LocalDateTime.now().format(DATE_FORMATTER);
    }

    private String generateUsageNumber() {
        return "USG-" + LocalDateTime.now().format(DATE_FORMATTER);
    }

    private String generateSuggestionNumber() {
        return "SUG-" + LocalDateTime.now().format(DATE_FORMATTER);
    }

    private String generateCheckNumber() {
        return "CHK-" + LocalDateTime.now().format(DATE_FORMATTER);
    }

    public List<InventoryCheckRecord> findCheckRecordsByPartId(Long partId) {
        return inventoryRepository.findById(partId)
                .map(checkRecordRepository::findBySparePartOrderByCheckTimeDesc)
                .orElse(Collections.emptyList());
    }
}