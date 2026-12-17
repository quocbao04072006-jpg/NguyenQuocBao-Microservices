package com.example.product_service.service;

import com.example.product_service.entity.Product;
import com.example.product_service.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryAlertScheduler {
    private static final Logger log = LoggerFactory.getLogger(InventoryAlertScheduler.class);
    private final ProductRepository productRepository;

    public InventoryAlertScheduler(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Scheduled(fixedRate = 10800000)
    public void alertLowStock() {
        List<Product> lowStock = productRepository.findAll().stream()
                .filter(product -> product.getQuantity() != null && product.getQuantity() <= 5)
                .toList();
        lowStock.forEach(product ->
                log.warn("Cảnh báo tồn kho thấp: productId={}, name={}, quantity={}",
                        product.getId(), product.getName(), product.getQuantity()));
    }
}
