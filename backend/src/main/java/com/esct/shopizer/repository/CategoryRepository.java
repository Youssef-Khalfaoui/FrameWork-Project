package com.esct.shopizer.repository;

import com.esct.shopizer.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    List<Category> findByStoreIdOrderBySortOrderAsc(Long storeId);
    List<Category> findByVisibleTrueAndStoreIdOrderBySortOrderAsc(Long storeId);
    List<Category> findByNameContainingIgnoreCase(String name);
}
