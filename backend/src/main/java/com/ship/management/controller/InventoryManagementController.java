package com.ship.management.controller;

import com.ship.management.entity.*;
import com.ship.management.service.InventoryManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryManagementController {

    @Autowired
    private InventoryManagementService inventoryManagementService;

    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SparePartCategory>> getAllCategories() {
        List<SparePartCategory> categories = inventoryManagementService.findAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<SparePartCategory> getCategoryById(@PathVariable Long id) {
        Optional<SparePartCategory> category = inventoryManagementService.findCategoryById(id);
        return category.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SparePartCategory> createCategory(
            @RequestBody SparePartCategory category,
            @RequestParam(required = false) Long parentId) {
        try {
            SparePartCategory savedCategory = inventoryManagementService.saveCategory(category, parentId);
            return ResponseEntity.ok(savedCategory);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SparePartCategory> updateCategory(
            @PathVariable Long id,
            @RequestBody SparePartCategory categoryDetails,
            @RequestParam(required = false) Long parentId) {
        Optional<SparePartCategory> category = inventoryManagementService.findCategoryById(id);
        if (category.isPresent()) {
            SparePartCategory existing = category.get();
            existing.setCategoryCode(categoryDetails.getCategoryCode());
            existing.setCategoryName(categoryDetails.getCategoryName());
            existing.setDescription(categoryDetails.getDescription());
            existing.setSortOrder(categoryDetails.getSortOrder());
            existing.setStatus(categoryDetails.getStatus());

            try {
                SparePartCategory updated = inventoryManagementService.saveCategory(existing, parentId);
                return ResponseEntity.ok(updated);
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        try {
            inventoryManagementService.deleteCategory(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/spare-parts")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllSpareParts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SparePartInventory> inventoryPage = inventoryManagementService.findAllInventory(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", inventoryPage.getContent());
        response.put("currentPage", inventoryPage.getNumber());
        response.put("totalItems", inventoryPage.getTotalElements());
        response.put("totalPages", inventoryPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/spare-parts/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SparePartInventory>> getSparePartsByShip(@PathVariable Long shipId) {
        List<SparePartInventory> inventory = inventoryManagementService.findAllInventoryByShipId(shipId);
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/spare-parts/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<SparePartInventory>> getLowStockItems() {
        List<SparePartInventory> lowStockItems = inventoryManagementService.findLowStockItems();
        return ResponseEntity.ok(lowStockItems);
    }

    @GetMapping("/spare-parts/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SparePartInventory>> searchSpareParts(
            @RequestParam String keyword) {
        List<SparePartInventory> results = inventoryManagementService.searchInventory(keyword);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/spare-parts/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<SparePartInventory> getSparePartById(@PathVariable Long id) {
        Optional<SparePartInventory> inventory = inventoryManagementService.findInventoryById(id);
        return inventory.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/spare-parts")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SparePartInventory> createSparePart(
            @RequestBody SparePartInventory inventory,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long shipId) {
        try {
            SparePartInventory savedInventory = inventoryManagementService.saveInventory(inventory, categoryId, shipId);
            return ResponseEntity.ok(savedInventory);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/spare-parts/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SparePartInventory> updateSparePart(
            @PathVariable Long id,
            @RequestBody SparePartInventory inventoryDetails,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long shipId) {
        Optional<SparePartInventory> inventory = inventoryManagementService.findInventoryById(id);
        if (inventory.isPresent()) {
            SparePartInventory existing = inventory.get();
            existing.setPartCode(inventoryDetails.getPartCode());
            existing.setPartName(inventoryDetails.getPartName());
            existing.setSpecification(inventoryDetails.getSpecification());
            existing.setModel(inventoryDetails.getModel());
            existing.setUnit(inventoryDetails.getUnit());
            existing.setMinimumStock(inventoryDetails.getMinimumStock());
            existing.setMaximumStock(inventoryDetails.getMaximumStock());
            existing.setUnitPrice(inventoryDetails.getUnitPrice());
            existing.setSupplier(inventoryDetails.getSupplier());
            existing.setManufacturer(inventoryDetails.getManufacturer());
            existing.setWarrantyPeriod(inventoryDetails.getWarrantyPeriod());
            existing.setLocation(inventoryDetails.getLocation());
            existing.setStatus(inventoryDetails.getStatus());
            existing.setDescription(inventoryDetails.getDescription());

            try {
                SparePartInventory updated = inventoryManagementService.saveInventory(existing, categoryId, shipId);
                return ResponseEntity.ok(updated);
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/spare-parts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSparePart(@PathVariable Long id) {
        if (inventoryManagementService.findInventoryById(id).isPresent()) {
            inventoryManagementService.deleteInventory(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/transactions/in")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryTransaction> processStockIn(
            @RequestBody InventoryTransaction transaction,
            @RequestParam Long partId,
            @RequestParam(required = false) Long shipId) {
        try {
            InventoryTransaction savedTransaction = 
                    inventoryManagementService.processStockIn(transaction, partId, shipId);
            return ResponseEntity.ok(savedTransaction);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/transactions/out")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryTransaction> processStockOut(
            @RequestBody InventoryTransaction transaction,
            @RequestParam Long partId,
            @RequestParam(required = false) Long shipId,
            @RequestParam(required = false) Long maintenancePlanId) {
        try {
            InventoryTransaction savedTransaction = 
                    inventoryManagementService.processStockOut(transaction, partId, shipId, maintenancePlanId);
            return ResponseEntity.ok(savedTransaction);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryTransaction> transactionPage = 
                inventoryManagementService.findAllTransactions(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", transactionPage.getContent());
        response.put("currentPage", transactionPage.getNumber());
        response.put("totalItems", transactionPage.getTotalElements());
        response.put("totalPages", transactionPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions/part/{partId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsByPart(@PathVariable Long partId) {
        List<InventoryTransaction> transactions = inventoryManagementService.findTransactionsByPartId(partId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<InventoryTransaction> getTransactionById(@PathVariable Long id) {
        Optional<InventoryTransaction> transaction = inventoryManagementService.findTransactionById(id);
        return transaction.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/purchase-suggestions")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllPurchaseSuggestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PurchaseSuggestion> suggestionPage = 
                inventoryManagementService.findAllPurchaseSuggestions(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", suggestionPage.getContent());
        response.put("currentPage", suggestionPage.getNumber());
        response.put("totalItems", suggestionPage.getTotalElements());
        response.put("totalPages", suggestionPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/purchase-suggestions/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PurchaseSuggestion>> getPendingPurchaseSuggestions() {
        List<PurchaseSuggestion> suggestions = inventoryManagementService.findPendingPurchaseSuggestions();
        return ResponseEntity.ok(suggestions);
    }

    @GetMapping("/purchase-suggestions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PurchaseSuggestion> getPurchaseSuggestionById(@PathVariable Long id) {
        Optional<PurchaseSuggestion> suggestion = inventoryManagementService.findPurchaseSuggestionById(id);
        return suggestion.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/purchase-suggestions/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PurchaseSuggestion> approvePurchaseSuggestion(
            @PathVariable Long id,
            @RequestParam String approvedBy) {
        try {
            PurchaseSuggestion approved = inventoryManagementService.approvePurchaseSuggestion(id, approvedBy);
            return ResponseEntity.ok(approved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/purchase-suggestions/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PurchaseSuggestion> rejectPurchaseSuggestion(
            @PathVariable Long id,
            @RequestParam String reason) {
        try {
            PurchaseSuggestion rejected = inventoryManagementService.rejectPurchaseSuggestion(id, reason);
            return ResponseEntity.ok(rejected);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/check-records")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryCheckRecord> createCheckRecord(
            @RequestBody InventoryCheckRecord record,
            @RequestParam Long partId,
            @RequestParam(required = false) Long shipId) {
        try {
            InventoryCheckRecord savedRecord = 
                    inventoryManagementService.createCheckRecord(record, partId, shipId);
            return ResponseEntity.ok(savedRecord);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/check-records/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryCheckRecord> approveCheckRecord(
            @PathVariable Long id,
            @RequestParam String approvedBy) {
        try {
            InventoryCheckRecord approved = inventoryManagementService.approveCheckRecord(id, approvedBy);
            return ResponseEntity.ok(approved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/check-records/part/{partId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<InventoryCheckRecord>> getCheckRecordsByPart(@PathVariable Long partId) {
        List<InventoryCheckRecord> records = inventoryManagementService.findCheckRecordsByPartId(partId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/usage-history/part/{partId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SparePartUsage>> getUsageHistoryByPart(@PathVariable Long partId) {
        List<SparePartUsage> usages = inventoryManagementService.findUsageHistoryByPartId(partId);
        return ResponseEntity.ok(usages);
    }

    @GetMapping("/usage-history/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<SparePartUsage>> getUsageHistoryByShip(@PathVariable Long shipId) {
        List<SparePartUsage> usages = inventoryManagementService.findUsageHistoryByShipId(shipId);
        return ResponseEntity.ok(usages);
    }
}