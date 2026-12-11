package com.example.order_service.controller;
import com.example.order_service.entity.CartItem;
import com.example.order_service.service.CartItemService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cart-items")
@CrossOrigin(origins="*")
public class CartItemController {
    private final CartItemService service;
    public CartItemController(CartItemService service) { this.service = service; }
    @GetMapping public List<CartItem> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public CartItem getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public ResponseEntity<CartItem> create(@Valid @RequestBody CartItem value) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value)); }
    @PutMapping("/{id}") public CartItem update(@PathVariable Long id, @Valid @RequestBody CartItem value) { return service.update(id, value); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
