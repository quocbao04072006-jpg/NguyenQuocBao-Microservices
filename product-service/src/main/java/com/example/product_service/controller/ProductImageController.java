package com.example.product_service.controller;
import com.example.product_service.entity.ProductImage;
import com.example.product_service.service.ProductImageService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/product-images")
@CrossOrigin(origins="*")
public class ProductImageController {
    private final ProductImageService service;
    public ProductImageController(ProductImageService service) { this.service = service; }
    @GetMapping public List<ProductImage> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public ProductImage getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public ResponseEntity<ProductImage> create(@Valid @RequestBody ProductImage value) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value)); }
    @PutMapping("/{id}") public ProductImage update(@PathVariable Long id, @Valid @RequestBody ProductImage value) { return service.update(id, value); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
