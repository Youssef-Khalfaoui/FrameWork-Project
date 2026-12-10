package com.esct.shopizer.repository;

import com.esct.shopizer.model.MerchantStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MerchantStoreRepository extends JpaRepository<MerchantStore, Long> {
    Optional<MerchantStore> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    List<MerchantStore> findByActiveTrue();
    long countByActiveTrue();
    List<MerchantStore> findByNameContainingIgnoreCase(String name);
}
