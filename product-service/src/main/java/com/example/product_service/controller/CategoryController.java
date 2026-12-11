package com.example.product_service.controller;
import com.example.product_service.entity.Category;
import com.example.product_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins="*")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service) { this.service = service; }
    @GetMapping public List<Category> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public Category getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public ResponseEntity<Category> create(@Valid @RequestBody Category value) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value)); }
    @PutMapping("/{id}") public Category update(@PathVariable Long id, @Valid @RequestBody Category value) { return service.update(id, value); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
