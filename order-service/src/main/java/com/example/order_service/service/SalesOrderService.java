package com.example.order_service.service;
import com.example.order_service.entity.SalesOrder;
import com.example.order_service.repository.SalesOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class SalesOrderService {
    private final SalesOrderRepository repository;
    public SalesOrderService(SalesOrderRepository repository) { this.repository = repository; }
    public List<SalesOrder> getAll() { return repository.findAll(); }
    public SalesOrder getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id)); }
    public SalesOrder create(SalesOrder value) { value.setId(null); return repository.save(value); }
    public SalesOrder update(Long id, SalesOrder value) { getById(id); value.setId(id); return repository.save(value); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
