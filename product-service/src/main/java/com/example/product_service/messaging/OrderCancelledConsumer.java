package com.example.product_service.messaging;

import com.example.product_service.dto.OrderCancelledEvent;
import com.example.product_service.config.RabbitMQConfig;
import com.example.product_service.entity.Product;
import com.example.product_service.repository.ProductRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderCancelledConsumer {
    private final ProductRepository productRepository;
    private final Set<String> processedEventIds = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public OrderCancelledConsumer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.CANCEL_QUEUE)
    @Transactional
    public void receive(OrderCancelledEvent event) {
        if (!processedEventIds.add(event.eventId())) return;
        for (var item : event.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + item.productId()));
            product.setQuantity(product.getQuantity() + item.quantity());
            productRepository.save(product);
        }
    }
}
