package com.example.product_service.service;
import com.example.product_service.entity.Product;
import com.example.product_service.repository.ProductRepository;
import com.example.product_service.dto.ProductRequest;
import com.example.product_service.dto.ProductResponse;
import com.example.product_service.exception.ResourceNotFoundException;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.BrandRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    public ProductService(ProductRepository repository, CategoryRepository categoryRepository, BrandRepository brandRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }
    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getQuantity(), product.getDescription(), product.getActive());
    }
    public List<ProductResponse> getAll() { return repository.findAll().stream().map(this::toResponse).toList(); }
    public Page<ProductResponse> search(String name, Pageable pageable) {
        Page<Product> page = name == null || name.isBlank()
                ? repository.findAll(pageable)
                : repository.findByNameContainingIgnoreCase(name.trim(), pageable);
        return page.map(this::toResponse);
    }
    public ProductResponse getById(Long id) { return toResponse(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + id))); }
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        product.setId(null);
        return toResponse(repository.save(product));
    }
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + id));
        applyRequest(product, request);
        return toResponse(repository.save(product));
    }
    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setDescription(request.description());
        product.setActive(request.active() == null ? true : request.active());
        if (request.categoryId() != null) product.setCategory(categoryRepository.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục: " + request.categoryId())));
        if (request.brandId() != null) product.setBrand(brandRepository.findById(request.brandId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu: " + request.brandId())));
    }
    public void delete(Long id) {
        Product product = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + id));
        repository.delete(product);
    }
}
