package com.esct.shopizer.service;

import com.esct.shopizer.exception.ConflictException;
import com.esct.shopizer.exception.ResourceNotFoundException;
import com.esct.shopizer.model.MerchantStore;
import com.esct.shopizer.repository.MerchantStoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MerchantStoreService {

    private final MerchantStoreRepository storeRepository;

    public MerchantStoreService(MerchantStoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Transactional(readOnly = true)
    public List<MerchantStore> findAll() {
        return storeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MerchantStore findById(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<MerchantStore> search(String name, Boolean active) {
        if (name != null && !name.isBlank()) {
            return storeRepository.findByNameContainingIgnoreCase(name.trim());
        }
        if (Boolean.TRUE.equals(active)) {
            return storeRepository.findByActiveTrue();
        }
        return storeRepository.findAll();
    }

    public MerchantStore create(MerchantStore store) {
        String normalizedCode = store.getCode().trim().toUpperCase();
        if (storeRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Store code already exists: " + normalizedCode);
        }
        store.setId(null);
        store.setCode(normalizedCode);
        store.setCurrency(store.getCurrency().trim().toUpperCase());
        store.setDefaultLanguage(store.getDefaultLanguage().trim().toLowerCase());
        return storeRepository.save(store);
    }

    public MerchantStore update(Long id, MerchantStore updated) {
        MerchantStore existing = findById(id);
        String normalizedCode = updated.getCode().trim().toUpperCase();
        if (!existing.getCode().equalsIgnoreCase(normalizedCode)
                && storeRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Store code already exists: " + normalizedCode);
        }
        existing.setCode(normalizedCode);
        existing.setName(updated.getName().trim());
        existing.setCurrency(updated.getCurrency().trim().toUpperCase());
        existing.setDefaultLanguage(updated.getDefaultLanguage().trim().toLowerCase());
        existing.setEmail(updated.getEmail().trim());
        existing.setPhone(updated.getPhone());
        existing.setActive(updated.isActive());
        return storeRepository.save(existing);
    }

    public void delete(Long id) {
        MerchantStore existing = findById(id);
        if (!existing.getOrders().isEmpty() || !existing.getProducts().isEmpty()) {
            throw new ConflictException("Cannot delete store with existing products or orders");
        }
        storeRepository.delete(existing);
    }
}
