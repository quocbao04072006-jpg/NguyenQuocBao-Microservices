package com.example.product_service.messaging;

import com.example.product_service.config.RabbitMQConfig;
import com.example.product_service.dto.OrderCreatedEvent;
import com.example.product_service.entity.Product;
import com.example.product_service.repository.ProductRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderCreatedConsumer {
    private final ProductRepository productRepository;
    private final Set<String> processedEventIds = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public OrderCreatedConsumer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    @Transactional
    public void receive(OrderCreatedEvent event) {
        if (!processedEventIds.add(event.eventId())) {
            return;
        }
        for (var item : event.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + item.productId()));
            Integer remaining = productRepository.findAvailableQuantity(item.productId());
            if (remaining == null || remaining < item.quantity()) {
                throw new IllegalArgumentException("Tồn kho không đủ cho sản phẩm: " + item.productId());
            }
            int updated = productRepository.consumeStock(item.productId(), item.quantity());
            if (updated == 0) {
                throw new IllegalArgumentException("Không thể cập nhật tồn kho cho sản phẩm: " + item.productId());
            }
        }
    }
}
