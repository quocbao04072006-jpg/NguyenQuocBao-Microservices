package com.example.order_service.service;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.repository.OrderItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class OrderItemService {
    private final OrderItemRepository repository;
    public OrderItemService(OrderItemRepository repository) { this.repository = repository; }
    public List<OrderItem> getAll() { return repository.findAll(); }
    public OrderItem getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found: " + id)); }
    public OrderItem create(OrderItem value) { value.setId(null); return repository.save(value); }
    public OrderItem update(Long id, OrderItem value) { getById(id); value.setId(id); return repository.save(value); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
