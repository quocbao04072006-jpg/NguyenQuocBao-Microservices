package com.example.product_service.service;
import com.example.product_service.entity.Brand;
import com.example.product_service.repository.BrandRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class BrandService {
    private final BrandRepository repository;
    public BrandService(BrandRepository repository) { this.repository = repository; }
    public List<Brand> getAll() { return repository.findAll(); }
    public Brand getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found: " + id)); }
    public Brand create(Brand brand) { brand.setId(null); return repository.save(brand); }
    public Brand update(Long id, Brand brand) { getById(id); brand.setId(id); return repository.save(brand); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
