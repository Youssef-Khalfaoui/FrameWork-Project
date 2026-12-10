package com.esct.shopizer.service;

import com.esct.shopizer.dto.DashboardSummary;
import com.esct.shopizer.model.OrderStatus;
import com.esct.shopizer.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final MerchantStoreRepository storeRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;

    public DashboardService(
            MerchantStoreRepository storeRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            CustomerOrderRepository orderRepository) {
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public DashboardSummary getSummary() {
        long totalStores = storeRepository.count();
        long activeStores = storeRepository.countByActiveTrue();
        long lowStockProducts = productRepository.countByStockQuantityLessThanEqual(5);
        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        BigDecimal totalRevenue = orderRepository.sumTotalAmountByStatusNot(OrderStatus.CANCELLED);

        return new DashboardSummary(
                totalStores,
                activeStores,
                categoryRepository.count(),
                productRepository.count(),
                lowStockProducts,
                customerRepository.count(),
                totalOrders,
                pendingOrders,
                totalRevenue
        );
    }
}
