package com.esct.shopizer.service;

import com.esct.shopizer.dto.ProductRequest;
import com.esct.shopizer.exception.BusinessRuleException;
import com.esct.shopizer.exception.ConflictException;
import com.esct.shopizer.exception.ResourceNotFoundException;
import com.esct.shopizer.model.Category;
import com.esct.shopizer.model.MerchantStore;
import com.esct.shopizer.model.Product;
import com.esct.shopizer.repository.CategoryRepository;
import com.esct.shopizer.repository.MerchantStoreRepository;
import com.esct.shopizer.repository.OrderItemRepository;
import com.esct.shopizer.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final MerchantStoreRepository storeRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(
            ProductRepository productRepository,
            MerchantStoreRepository storeRepository,
            CategoryRepository categoryRepository,
            OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Product> findByStoreId(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new ResourceNotFoundException("MerchantStore not found with id: " + storeId);
        }
        return productRepository.findByStoreId(storeId);
    }

    @Transactional(readOnly = true)
    public List<Product> findByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        return productRepository.findByCategoriesId(categoryId);
    }

    @Transactional(readOnly = true)
    public List<Product> search(String name, BigDecimal minPrice, BigDecimal maxPrice, Boolean active) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessRuleException("minPrice cannot be greater than maxPrice");
        }
        List<Product> base;
        if (name != null && !name.isBlank()) {
            base = productRepository.findByNameContainingIgnoreCase(name.trim());
        } else if (minPrice != null && maxPrice != null) {
            base = productRepository.findByPriceBetween(minPrice, maxPrice);
        } else if (Boolean.TRUE.equals(active)) {
            base = productRepository.findByActiveTrue();
        } else {
            base = productRepository.findAll();
        }

        return base.stream()
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .filter(p -> active == null || p.isActive() == active)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Product> findLowStock(int threshold) {
        if (threshold < 0) {
            throw new BusinessRuleException("Stock threshold must be >= 0");
        }
        return productRepository.findByStockQuantityLessThanEqual(threshold);
    }

    public Product create(ProductRequest request) {
        String normalizedSku = request.sku().trim().toUpperCase();
        if (productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            throw new ConflictException("Product SKU already exists: " + normalizedSku);
        }
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));

        Set<Category> categories = resolveCategories(request.categoryIds(), store.getId());

        Product product = new Product();
        product.setSku(normalizedSku);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.active() != null ? request.active() : true);
        product.setImageUrl(request.imageUrl());
        product.setStore(store);
        product.setCategories(categories);
        return productRepository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product existing = findById(id);
        String normalizedSku = request.sku().trim().toUpperCase();
        if (!existing.getSku().equalsIgnoreCase(normalizedSku)
                && productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            throw new ConflictException("Product SKU already exists: " + normalizedSku);
        }
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));

        existing.setSku(normalizedSku);
        existing.setName(request.name().trim());
        existing.setDescription(request.description());
        existing.setPrice(request.price());
        existing.setStockQuantity(request.stockQuantity());
        if (request.active() != null) {
            existing.setActive(request.active());
        }
        existing.setImageUrl(request.imageUrl());
        existing.setStore(store);
        if (request.categoryIds() != null) {
            existing.setCategories(resolveCategories(request.categoryIds(), store.getId()));
        }
        return productRepository.save(existing);
    }

    public Product addCategory(Long productId, Long categoryId) {
        Product product = findById(productId);
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        if (!category.getStore().getId().equals(product.getStore().getId())) {
            throw new BusinessRuleException("Category and product must belong to the same store");
        }
        product.getCategories().add(category);
        return productRepository.save(product);
    }

    public Product removeCategory(Long productId, Long categoryId) {
        Product product = findById(productId);
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        product.getCategories().remove(category);
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product existing = findById(id);
        if (orderItemRepository.existsByProductId(id)) {
            throw new ConflictException("Cannot delete product referenced by existing orders");
        }
        productRepository.delete(existing);
    }

    private Set<Category> resolveCategories(Set<Long> categoryIds, Long storeId) {
        Set<Category> categories = new HashSet<>();
        if (categoryIds == null || categoryIds.isEmpty()) {
            return categories;
        }
        for (Long categoryId : categoryIds) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
            if (!category.getStore().getId().equals(storeId)) {
                throw new BusinessRuleException("Category " + categoryId + " does not belong to store " + storeId);
            }
            categories.add(category);
        }
        return categories;
    }
}
