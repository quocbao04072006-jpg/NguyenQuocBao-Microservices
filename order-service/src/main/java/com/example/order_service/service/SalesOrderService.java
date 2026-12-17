package com.example.order_service.service;
import com.example.order_service.entity.SalesOrder;
import com.example.order_service.repository.SalesOrderRepository;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.dto.OrderCancelledEvent;
import com.example.order_service.messaging.OrderEventProducer;
import com.example.order_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class SalesOrderService {
    private final SalesOrderRepository repository;
    private final ProductClient productClient;
    private final OrderEventProducer orderEventProducer;
    public SalesOrderService(SalesOrderRepository repository, ProductClient productClient, OrderEventProducer orderEventProducer) {
        this.repository = repository;
        this.productClient = productClient;
        this.orderEventProducer = orderEventProducer;
    }
    public List<OrderResponse> getAll() { return repository.findAll().stream().map(this::toResponse).toList(); }
    public OrderResponse getById(Long id) { return toResponse(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + id))); }
    private OrderResponse toResponse(SalesOrder order) {
        var items = order.getItems().stream()
                .map(item -> new OrderResponse.OrderItemResponse(item.getId(), item.getProductId(), item.getQuantity(), item.getUnitPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getStatus(), order.getTotalAmount(),
                order.getShippingAddress(), order.getCreatedAt(), items);
    }
    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        SalesOrder order = new SalesOrder();
        order.setCustomerId(request.customerId());
        order.setShippingAddress(request.shippingAddress());
        order.setStatus("PENDING");
        BigDecimal total = BigDecimal.ZERO;
        for (var itemRequest : request.items()) {
            ProductResponse product = productClient.getById(itemRequest.productId());
            if (Boolean.FALSE.equals(product.active())) throw new IllegalArgumentException("Sản phẩm không còn hoạt động: " + product.id());
            if (product.quantity() < itemRequest.quantity()) throw new IllegalArgumentException("Sản phẩm '" + product.name() + "' không đủ tồn kho");
            OrderItem item = new OrderItem();
            item.setProductId(product.id());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.price());
            order.addItem(item);
            total = total.add(product.price().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }
        order.setTotalAmount(total);
        SalesOrder saved = repository.save(order);
        orderEventProducer.sendOrderCreated(saved);
        return toResponse(saved);
    }
    public OrderResponse update(Long id, SalesOrder value) {
        SalesOrder existing = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + id));
        existing.setStatus(value.getStatus());
        existing.setShippingAddress(value.getShippingAddress());
        return toResponse(repository.save(existing));
    }
    public void delete(Long id) {
        SalesOrder order = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + id));
        repository.delete(order);
    }
    @Transactional
    public OrderResponse cancel(Long id) {
        SalesOrder order = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + id));
        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException("Đơn hàng đã được hủy");
        }
        if ("COMPLETED".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException("Không thể hủy đơn hàng đã hoàn thành");
        }
        order.setStatus("CANCELLED");
        SalesOrder saved = repository.save(order);
        var items = saved.getItems().stream()
                .map(item -> new OrderCancelledEvent.OrderItemEvent(item.getProductId(), item.getQuantity()))
                .toList();
        orderEventProducer.sendOrderCancelled(new OrderCancelledEvent(
                UUID.randomUUID().toString(), saved.getId(), items));
        return toResponse(saved);
    }
}
