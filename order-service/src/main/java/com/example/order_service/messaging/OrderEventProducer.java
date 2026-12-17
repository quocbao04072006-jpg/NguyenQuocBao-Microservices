package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.OrderCreatedEvent;
import com.example.order_service.dto.OrderCancelledEvent;
import com.example.order_service.entity.SalesOrder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;

import java.util.UUID;

@Component
public class OrderEventProducer {
    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);
    private final RabbitTemplate rabbitTemplate;
    public OrderEventProducer(RabbitTemplate rabbitTemplate) { this.rabbitTemplate = rabbitTemplate; }

    public void sendOrderCreated(SalesOrder order) {
        var items = order.getItems().stream()
                .map(item -> new OrderCreatedEvent.OrderItemEvent(
                        item.getProductId(), item.getVariantId(), item.getQuantity()))
                .toList();
        var event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items);
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, event);
        } catch (AmqpException ex) {
            log.warn("Không thể gửi sự kiện order.created: RabbitMQ chưa sẵn sàng, orderId={}", order.getId());
        }
    }
    public void sendOrderCancelled(OrderCancelledEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.CANCEL_ROUTING_KEY, event);
        } catch (AmqpException ex) {
            log.warn("Không thể gửi sự kiện order.cancelled: RabbitMQ chưa sẵn sàng, orderId={}", event.orderId());
        }
    }
}
