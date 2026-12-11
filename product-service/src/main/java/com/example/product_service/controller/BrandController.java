package com.example.product_service.controller;
import com.example.product_service.entity.Brand;
import com.example.product_service.service.BrandService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/brands")
@CrossOrigin(origins="*")
public class BrandController {
    private final BrandService service;
    public BrandController(BrandService service) { this.service = service; }
    @GetMapping public List<Brand> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public Brand getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public ResponseEntity<Brand> create(@Valid @RequestBody Brand value) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value)); }
    @PutMapping("/{id}") public Brand update(@PathVariable Long id, @Valid @RequestBody Brand value) { return service.update(id, value); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
