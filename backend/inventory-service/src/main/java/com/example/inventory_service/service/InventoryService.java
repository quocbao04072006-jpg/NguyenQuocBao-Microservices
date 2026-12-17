package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryRequest;
import com.example.inventory_service.dto.StockTransactionRequest;
import com.example.inventory_service.entity.Inventory;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.exception.BusinessException;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.repository.InventoryRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository transactionRepository;

    public InventoryService(InventoryRepository inventoryRepository, InventoryTransactionRepository transactionRepository) {
        this.inventoryRepository = inventoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Inventory> getAll() { return inventoryRepository.findAll(); }

    public Inventory getByVariantId(Long variantId) {
        return inventoryRepository.findByVariantId(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tồn kho cho biến thể: " + variantId));
    }

    public Inventory create(InventoryRequest request) {
        if (inventoryRepository.findByVariantId(request.variantId()).isPresent()) {
            throw new BusinessException("Biến thể đã có bản ghi tồn kho");
        }
        Inventory inventory = new Inventory();
        inventory.setVariantId(request.variantId());
        inventory.setQuantity(request.quantity());
        inventory.setReservedQuantity(request.reservedQuantity() == null ? 0 : request.reservedQuantity());
        inventory.setReorderLevel(request.reorderLevel() == null ? 0 : request.reorderLevel());
        return inventoryRepository.save(inventory);
    }

    public Inventory update(Long variantId, InventoryRequest request) {
        Inventory inventory = getByVariantId(variantId);
        inventory.setQuantity(request.quantity());
        inventory.setReservedQuantity(request.reservedQuantity() == null ? 0 : request.reservedQuantity());
        inventory.setReorderLevel(request.reorderLevel() == null ? 0 : request.reorderLevel());
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public Inventory stockIn(StockTransactionRequest request) {
        Inventory inventory = getByVariantId(request.variantId());
        inventory.setQuantity(inventory.getQuantity() + request.quantity());
        Inventory saved = inventoryRepository.save(inventory);
        saveTransaction(request, "stock_in", request.quantity());
        return saved;
    }

    @Transactional
    public Inventory stockOut(StockTransactionRequest request) {
        Inventory inventory = getByVariantId(request.variantId());
        if (inventory.getQuantity() - inventory.getReservedQuantity() < request.quantity()) {
            throw new BusinessException("Tồn kho khả dụng không đủ");
        }
        inventory.setQuantity(inventory.getQuantity() - request.quantity());
        Inventory saved = inventoryRepository.save(inventory);
        saveTransaction(request, "stock_out", -request.quantity());
        return saved;
    }

    public List<InventoryTransaction> getTransactions() { return transactionRepository.findAll(); }

    private void saveTransaction(StockTransactionRequest request, String type, int quantityChange) {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setVariantId(request.variantId());
        transaction.setUserId(request.userId());
        transaction.setType(type);
        transaction.setQuantityChange(quantityChange);
        transaction.setReferenceType(request.referenceType());
        transaction.setReferenceId(request.referenceId());
        transaction.setNote(request.note());
        transactionRepository.save(transaction);
    }
}
