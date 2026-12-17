package com.example.promotion_service.controller;

import com.example.promotion_service.dto.VoucherRequest;
import com.example.promotion_service.dto.VoucherValidationRequest;
import com.example.promotion_service.dto.VoucherValidationResponse;
import com.example.promotion_service.entity.Voucher;
import com.example.promotion_service.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherController {
    private final VoucherService service;

    public VoucherController(VoucherService service) { this.service = service; }

    @GetMapping
    public List<Voucher> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public Voucher getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public ResponseEntity<Voucher> create(@Valid @RequestBody VoucherRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public Voucher update(@PathVariable Long id, @Valid @RequestBody VoucherRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate")
    public VoucherValidationResponse validate(@Valid @RequestBody VoucherValidationRequest request) {
        return service.validate(request);
    }
}
