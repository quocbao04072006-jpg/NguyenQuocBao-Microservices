package com.example.customer_service.service;

import com.example.customer_service.dto.ContactRequest;
import com.example.customer_service.entity.Contact;
import com.example.customer_service.exception.ResourceNotFoundException;
import com.example.customer_service.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {
    private final ContactRepository repository;

    public ContactService(ContactRepository repository) { this.repository = repository; }

    public List<Contact> getAll() { return repository.findAll(); }

    public Contact getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy liên hệ: " + id));
    }

    public Contact create(ContactRequest request) {
        Contact contact = new Contact();
        contact.setUserId(request.userId());
        contact.setName(request.name());
        contact.setEmail(request.email());
        contact.setPhone(request.phone());
        contact.setSubject(request.subject());
        contact.setMessage(request.message());
        return repository.save(contact);
    }

    public void delete(Long id) { repository.delete(getById(id)); }
}
