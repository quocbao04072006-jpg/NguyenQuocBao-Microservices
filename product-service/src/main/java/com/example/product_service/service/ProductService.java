package com.example.product_service.service;
import com.example.product_service.entity.Product;
import com.example.product_service.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;
    public ProductService(ProductRepository repository) { this.repository = repository; }
    public List<Product> getAll() { return repository.findAll(); }
    public Product getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id)); }
    public Product create(Product product) { product.setId(null); return repository.save(product); }
    public Product update(Long id, Product product) { getById(id); product.setId(id); return repository.save(product); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
