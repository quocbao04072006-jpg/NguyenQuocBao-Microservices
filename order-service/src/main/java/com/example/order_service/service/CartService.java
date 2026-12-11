package com.example.order_service.service;
import com.example.order_service.entity.Cart;
import com.example.order_service.repository.CartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CartService {
    private final CartRepository repository;
    public CartService(CartRepository repository) { this.repository = repository; }
    public List<Cart> getAll() { return repository.findAll(); }
    public Cart getById(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found: " + id)); }
    public Cart create(Cart value) { value.setId(null); return repository.save(value); }
    public Cart update(Long id, Cart value) { getById(id); value.setId(id); return repository.save(value); }
    public void delete(Long id) { repository.delete(getById(id)); }
}
