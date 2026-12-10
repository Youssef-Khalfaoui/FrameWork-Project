package com.esct.shopizer.service;

import com.esct.shopizer.dto.CustomerRequest;
import com.esct.shopizer.exception.ConflictException;
import com.esct.shopizer.exception.ResourceNotFoundException;
import com.esct.shopizer.model.Customer;
import com.esct.shopizer.model.MerchantStore;
import com.esct.shopizer.repository.CustomerRepository;
import com.esct.shopizer.repository.MerchantStoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final MerchantStoreRepository storeRepository;

    public CustomerService(CustomerRepository customerRepository, MerchantStoreRepository storeRepository) {
        this.customerRepository = customerRepository;
        this.storeRepository = storeRepository;
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Customer> findByStoreId(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new ResourceNotFoundException("MerchantStore not found with id: " + storeId);
        }
        return customerRepository.findByStoreId(storeId);
    }

    @Transactional(readOnly = true)
    public List<Customer> search(String keyword, String city) {
        List<Customer> base;
        if (keyword != null && !keyword.isBlank()) {
            String q = keyword.trim();
            base = customerRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, q);
        } else if (city != null && !city.isBlank()) {
            base = customerRepository.findByCityIgnoreCase(city.trim());
        } else {
            base = customerRepository.findAll();
        }
        if (city != null && !city.isBlank()) {
            String targetCity = city.trim();
            return base.stream()
                    .filter(c -> c.getCity() != null && c.getCity().equalsIgnoreCase(targetCity))
                    .toList();
        }
        return base;
    }

    public Customer create(CustomerRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (customerRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Customer email already exists: " + normalizedEmail);
        }
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));

        Customer customer = new Customer();
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(request.phone());
        customer.setBillingAddress(request.billingAddress().trim());
        customer.setCity(request.city().trim());
        customer.setCountry(request.country().trim());
        customer.setStore(store);
        return customerRepository.save(customer);
    }

    public Customer update(Long id, CustomerRequest request) {
        Customer existing = findById(id);
        String normalizedEmail = request.email().trim().toLowerCase();
        if (!existing.getEmail().equalsIgnoreCase(normalizedEmail)
                && customerRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Customer email already exists: " + normalizedEmail);
        }
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));

        existing.setFirstName(request.firstName().trim());
        existing.setLastName(request.lastName().trim());
        existing.setEmail(normalizedEmail);
        existing.setPhone(request.phone());
        existing.setBillingAddress(request.billingAddress().trim());
        existing.setCity(request.city().trim());
        existing.setCountry(request.country().trim());
        existing.setStore(store);
        return customerRepository.save(existing);
    }

    public void delete(Long id) {
        Customer existing = findById(id);
        if (!existing.getOrders().isEmpty()) {
            throw new ConflictException("Cannot delete customer with existing orders");
        }
        customerRepository.delete(existing);
    }
}
