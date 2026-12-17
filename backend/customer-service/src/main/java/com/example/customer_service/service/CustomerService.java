package com.example.customer_service.service;

import com.example.customer_service.dto.UserRequest;
import com.example.customer_service.entity.UserAccount;
import com.example.customer_service.exception.BusinessException;
import com.example.customer_service.exception.ResourceNotFoundException;
import com.example.customer_service.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private final UserAccountRepository repository;

    public CustomerService(UserAccountRepository repository) { this.repository = repository; }

    public List<UserAccount> getAll() { return repository.findAll(); }

    public UserAccount getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng: " + id));
    }

    public UserAccount create(UserRequest request) {
        if (repository.findByEmail(request.email()).isPresent()) {
            throw new BusinessException("Email đã được sử dụng");
        }
        UserAccount user = new UserAccount();
        applyRequest(user, request);
        return repository.save(user);
    }

    public UserAccount update(Long id, UserRequest request) {
        UserAccount user = getById(id);
        applyRequest(user, request);
        return repository.save(user);
    }

    public void delete(Long id) { repository.delete(getById(id)); }

    private void applyRequest(UserAccount user, UserRequest request) {
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPassword(request.password());
        user.setRole(request.role() == null || request.role().isBlank() ? "customer" : request.role());
        user.setStatus(request.status() == null || request.status().isBlank() ? "active" : request.status());
    }
}
