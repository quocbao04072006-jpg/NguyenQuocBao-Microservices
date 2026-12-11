package com.example.order_service.controller;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.service.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order-items")
@CrossOrigin(origins="*")
public class OrderItemController {
    private final OrderItemService service;
    public OrderItemController(OrderItemService service) { this.service = service; }
    @GetMapping public List<OrderItem> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public OrderItem getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public ResponseEntity<OrderItem> create(@Valid @RequestBody OrderItem value) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value)); }
    @PutMapping("/{id}") public OrderItem update(@PathVariable Long id, @Valid @RequestBody OrderItem value) { return service.update(id, value); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
