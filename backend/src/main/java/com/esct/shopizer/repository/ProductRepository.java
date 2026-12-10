package com.esct.shopizer.repository;

import com.esct.shopizer.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCase(String sku);
    List<Product> findByStoreId(Long storeId);
    List<Product> findByCategoriesId(Long categoryId);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<Product> findByActiveTrue();
    List<Product> findByStockQuantityLessThanEqual(Integer threshold);
    long countByStockQuantityLessThanEqual(Integer threshold);
}
