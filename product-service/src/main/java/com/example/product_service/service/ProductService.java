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
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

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
        Integer quantity = repository.findAvailableQuantity(product.getId());
        return new ProductResponse(product.getId(), normalizeText(product.getName()), product.getPrice(),
                quantity == null ? 0 : quantity, normalizeText(product.getDescription()), "published".equalsIgnoreCase(product.getStatus()));
    }
    public List<ProductResponse> getAll() { return repository.findAll().stream().map(this::toResponse).toList(); }
    private String normalizeText(String value) {
        if (value == null) return null;
        if (value.contains("Ã") || value.contains("Ä") || value.contains("Â")) {
            return new String(value.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
        }
        return value;
    }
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
        product.setDescription(request.description());
        product.setActive(request.active() == null ? true : request.active());
        String slugBase = java.text.Normalizer.normalize(request.name(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        product.setSlug((slugBase.isBlank() ? "product" : slugBase) + "-" + System.currentTimeMillis());
        product.setSku("SKU-" + System.currentTimeMillis());
        if (request.categoryId() != null) product.setCategory(categoryRepository.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục: " + request.categoryId())));
        else product.setCategory(categoryRepository.findAll().stream().findFirst().orElse(null));
        if (request.brandId() != null) product.setBrand(brandRepository.findById(request.brandId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu: " + request.brandId())));
    }
    public void delete(Long id) {
        Product product = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + id));
        repository.delete(product);
    }
}
