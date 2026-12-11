package com.example.product_service.service;
import com.example.product_service.entity.ProductImage;
import com.example.product_service.repository.ProductImageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ProductImageService {
    private final ProductImageRepository repository;
    public ProductImageService(ProductImageRepository repository) { this.repository = repository; }
    public List<ProductImage> getAll() { return repository.findAll(); }
    public ProductImage getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product image not found: " + id)); }
    public ProductImage create(ProductImage image) { image.setId(null); return repository.save(image); }
    public ProductImage update(Long id, ProductImage image) { getById(id); image.setId(id); return repository.save(image); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
