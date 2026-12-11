package com.example.order_service.controller;
import com.example.order_service.entity.Cart;
import com.example.order_service.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/carts")
@CrossOrigin(origins="*")
public class CartController {
    private final CartService service;
    public CartController(CartService service) { this.service = service; }
    @GetMapping public List<Cart> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public Cart getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public ResponseEntity<Cart> create(@Valid @RequestBody Cart value) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value)); }
    @PutMapping("/{id}") public Cart update(@PathVariable Long id, @Valid @RequestBody Cart value) { return service.update(id, value); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
