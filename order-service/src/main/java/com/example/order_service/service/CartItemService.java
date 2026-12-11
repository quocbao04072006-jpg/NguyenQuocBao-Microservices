package com.example.order_service.service;
import com.example.order_service.entity.CartItem;
import com.example.order_service.repository.CartItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CartItemService {
    private final CartItemRepository repository;
    public CartItemService(CartItemRepository repository) { this.repository = repository; }
    public List<CartItem> getAll() { return repository.findAll(); }
    public CartItem getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found: " + id)); }
    public CartItem create(CartItem value) { value.setId(null); return repository.save(value); }
    public CartItem update(Long id, CartItem value) { getById(id); value.setId(id); return repository.save(value); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
