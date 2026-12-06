package com.esct.shopizer.service;

import com.esct.shopizer.dto.CategoryRequest;
import com.esct.shopizer.exception.ConflictException;
import com.esct.shopizer.exception.ResourceNotFoundException;
import com.esct.shopizer.model.Category;
import com.esct.shopizer.model.MerchantStore;
import com.esct.shopizer.repository.CategoryRepository;
import com.esct.shopizer.repository.MerchantStoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final MerchantStoreRepository storeRepository;

    public CategoryService(CategoryRepository categoryRepository, MerchantStoreRepository storeRepository) {
        this.categoryRepository = categoryRepository;
        this.storeRepository = storeRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Category> findByStoreId(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new ResourceNotFoundException("MerchantStore not found with id: " + storeId);
        }
        return categoryRepository.findByStoreIdOrderBySortOrderAsc(storeId);
    }

    @Transactional(readOnly = true)
    public List<Category> searchByName(String name) {
        if (name == null || name.isBlank()) {
            return categoryRepository.findAll();
        }
        return categoryRepository.findByNameContainingIgnoreCase(name.trim());
    }

    public Category create(CategoryRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (categoryRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Category code already exists: " + normalizedCode);
        }
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));

        Category category = new Category();
        category.setCode(normalizedCode);
        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
        category.setVisible(request.visible() != null ? request.visible() : true);
        category.setStore(store);
        return categoryRepository.save(category);
    }

    public Category update(Long id, CategoryRequest request) {
        Category existing = findById(id);
        String normalizedCode = request.code().trim().toUpperCase();
        if (!existing.getCode().equalsIgnoreCase(normalizedCode)
                && categoryRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Category code already exists: " + normalizedCode);
        }
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));

        existing.setCode(normalizedCode);
        existing.setName(request.name().trim());
        existing.setDescription(request.description());
        if (request.sortOrder() != null) {
            existing.setSortOrder(request.sortOrder());
        }
        if (request.visible() != null) {
            existing.setVisible(request.visible());
        }
        existing.setStore(store);
        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        Category existing = findById(id);
        if (!existing.getProducts().isEmpty()) {
            throw new ConflictException("Cannot delete category that still contains products");
        }
        categoryRepository.delete(existing);
    }
}
