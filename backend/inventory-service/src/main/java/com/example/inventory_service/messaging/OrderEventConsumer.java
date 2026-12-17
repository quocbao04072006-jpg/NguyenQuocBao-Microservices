package com.example.inventory_service.messaging;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.OrderCancelledEvent;
import com.example.inventory_service.dto.OrderCreatedEvent;
import com.example.inventory_service.entity.ProcessedEvent;
import com.example.inventory_service.exception.BusinessException;
import com.example.inventory_service.repository.InventoryRepository;
import com.example.inventory_service.repository.ProcessedEventRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderEventConsumer {
    private final InventoryRepository inventoryRepository;
    private final ProcessedEventRepository processedEventRepository;

    public OrderEventConsumer(InventoryRepository inventoryRepository,
                              ProcessedEventRepository processedEventRepository) {
        this.inventoryRepository = inventoryRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_CREATED_QUEUE)
    @Transactional
    public void onOrderCreated(OrderCreatedEvent event) {
        if (processedEventRepository.findByEventId(event.eventId()).isPresent()) {
            return;
        }
        for (var item : event.items()) {
            Long variantId = item.variantId() == null ? item.productId() : item.variantId();
            var inventory = inventoryRepository.findByVariantId(variantId)
                    .orElseThrow(() -> new BusinessException("Không tìm thấy tồn kho biến thể: " + item.productId()));
            int available = inventory.getQuantity() - inventory.getReservedQuantity();
            if (available < item.quantity()) {
                throw new BusinessException("Tồn kho không đủ cho biến thể: " + item.productId());
            }
            inventory.setQuantity(inventory.getQuantity() - item.quantity());
            inventoryRepository.save(inventory);
        }
        markProcessed(event.eventId(), "order.created");
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_CANCELLED_QUEUE)
    @Transactional
    public void onOrderCancelled(OrderCancelledEvent event) {
        if (processedEventRepository.findByEventId(event.eventId()).isPresent()) {
            return;
        }
        for (var item : event.items()) {
            Long variantId = item.variantId() == null ? item.productId() : item.variantId();
            var inventory = inventoryRepository.findByVariantId(variantId)
                    .orElseThrow(() -> new BusinessException("Không tìm thấy tồn kho biến thể: " + item.productId()));
            inventory.setQuantity(inventory.getQuantity() + item.quantity());
            inventoryRepository.save(inventory);
        }
        markProcessed(event.eventId(), "order.cancelled");
    }

    private void markProcessed(String eventId, String eventType) {
        ProcessedEvent processedEvent = new ProcessedEvent();
        processedEvent.setEventId(eventId);
        processedEvent.setEventType(eventType);
        processedEventRepository.save(processedEvent);
    }
}
