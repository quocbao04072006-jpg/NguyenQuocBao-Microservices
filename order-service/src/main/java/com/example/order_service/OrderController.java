package com.example.order_service;

import com.example.order_service.entity.SalesOrder;
import com.example.order_service.service.SalesOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    private final SalesOrderService service;
    private final RestClient restClient;

    public OrderController(SalesOrderService service, RestClient.Builder builder) {
        this.service = service;
        this.restClient = builder.baseUrl("http://localhost:8081").build();
    }

    @GetMapping
    public List<SalesOrder> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public SalesOrder getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<SalesOrder> create(@Valid @RequestBody SalesOrder value) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value));
    }

    @PutMapping("/{id}")
    public SalesOrder update(@PathVariable Long id, @Valid @RequestBody SalesOrder value) {
        return service.update(id, value);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/product/{id}")
    public String getProduct(@PathVariable Long id) {
        return restClient.get().uri("/api/products/{id}", id).retrieve().body(String.class);
    }
}