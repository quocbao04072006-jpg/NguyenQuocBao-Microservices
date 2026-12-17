package com.example.inventory_service.controller;

import com.example.inventory_service.dto.InventoryRequest;
import com.example.inventory_service.dto.StockTransactionRequest;
import com.example.inventory_service.entity.Inventory;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @GetMapping
    public List<Inventory> getAll() { return service.getAll(); }

    @GetMapping("/{variantId}")
    public Inventory getByVariantId(@PathVariable Long variantId) { return service.getByVariantId(variantId); }

    @PostMapping
    public ResponseEntity<Inventory> create(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{variantId}")
    public Inventory update(@PathVariable Long variantId, @Valid @RequestBody InventoryRequest request) {
        return service.update(variantId, request);
    }

    @PostMapping("/stock-in")
    public Inventory stockIn(@Valid @RequestBody StockTransactionRequest request) {
        return service.stockIn(request);
    }

    @PostMapping("/stock-out")
    public Inventory stockOut(@Valid @RequestBody StockTransactionRequest request) {
        return service.stockOut(request);
    }

    @GetMapping("/transactions")
    public List<InventoryTransaction> getTransactions() { return service.getTransactions(); }
}
