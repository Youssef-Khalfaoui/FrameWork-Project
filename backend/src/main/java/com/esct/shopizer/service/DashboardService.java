package com.esct.shopizer.service;

import com.esct.shopizer.dto.DashboardSummary;
import com.esct.shopizer.model.CustomerOrder;
import com.esct.shopizer.model.MerchantStore;
import com.esct.shopizer.model.OrderStatus;
import com.esct.shopizer.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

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
        List<MerchantStore> stores = storeRepository.findAll();
        long activeStores = stores.stream().filter(MerchantStore::isActive).count();
        long lowStockProducts = productRepository.findByStockQuantityLessThanEqual(5).size();
        List<CustomerOrder> orders = orderRepository.findAll();
        long pendingOrders = orders.stream().filter(o -> o.getStatus() == OrderStatus.PENDING).count();
        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(CustomerOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSummary(
                stores.size(),
                activeStores,
                categoryRepository.count(),
                productRepository.count(),
                lowStockProducts,
                customerRepository.count(),
                orders.size(),
                pendingOrders,
                totalRevenue
        );
    }
}
