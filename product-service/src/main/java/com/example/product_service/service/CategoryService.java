package com.example.product_service.service;
import com.example.product_service.entity.Category;
import com.example.product_service.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository repository;
    public CategoryService(CategoryRepository repository) { this.repository = repository; }
    public List<Category> getAll() { return repository.findAll(); }
    public Category getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found: " + id)); }
    public Category create(Category category) { category.setId(null); return repository.save(category); }
    public Category update(Long id, Category category) { getById(id); category.setId(id); return repository.save(category); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
