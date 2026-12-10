package com.esct.shopizer.repository;

import com.esct.shopizer.model.CustomerOrder;
import com.esct.shopizer.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByOrderNumberIgnoreCase(String orderNumber);
    boolean existsByOrderNumberIgnoreCase(String orderNumber);
    List<CustomerOrder> findByStoreIdOrderByOrderDateDesc(Long storeId);
    List<CustomerOrder> findByCustomerIdOrderByOrderDateDesc(Long customerId);
    List<CustomerOrder> findByStatusOrderByOrderDateDesc(OrderStatus status);
    List<CustomerOrder> findByStoreIdAndStatusOrderByOrderDateDesc(Long storeId, OrderStatus status);
    long countByStatus(OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM CustomerOrder o WHERE o.status <> :excludedStatus")
    BigDecimal sumTotalAmountByStatusNot(@Param("excludedStatus") OrderStatus excludedStatus);
}
