package com.esct.shopizer.service;

import com.esct.shopizer.dto.OrderRequest;
import com.esct.shopizer.exception.BusinessRuleException;
import com.esct.shopizer.exception.ConflictException;
import com.esct.shopizer.exception.ResourceNotFoundException;
import com.esct.shopizer.model.*;
import com.esct.shopizer.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CustomerOrderService {

    private final CustomerOrderRepository orderRepository;
    private final MerchantStoreRepository storeRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CustomerOrderService(
            CustomerOrderRepository orderRepository,
            MerchantStoreRepository storeRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.storeRepository = storeRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> findAll() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public CustomerOrder findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> findByStoreId(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new ResourceNotFoundException("MerchantStore not found with id: " + storeId);
        }
        return orderRepository.findByStoreIdOrderByOrderDateDesc(storeId);
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> findByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> search(OrderStatus status, Long storeId) {
        if (storeId != null && status != null) {
            return orderRepository.findByStoreIdAndStatusOrderByOrderDateDesc(storeId, status);
        }
        if (status != null) {
            return orderRepository.findByStatusOrderByOrderDateDesc(status);
        }
        if (storeId != null) {
            return orderRepository.findByStoreIdOrderByOrderDateDesc(storeId);
        }
        return orderRepository.findAll();
    }

    public CustomerOrder create(OrderRequest request) {
        MerchantStore store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("MerchantStore not found with id: " + request.storeId()));
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        if (!customer.getStore().getId().equals(store.getId())) {
            throw new BusinessRuleException("Customer does not belong to the selected store");
        }

        String orderNumber = (request.orderNumber() != null && !request.orderNumber().isBlank())
                ? request.orderNumber().trim().toUpperCase()
                : "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if (orderRepository.existsByOrderNumberIgnoreCase(orderNumber)) {
            throw new ConflictException("Order number already exists: " + orderNumber);
        }

        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(request.shippingAddress().trim());
        order.setOrderDate(LocalDateTime.now());
        order.setStore(store);
        order.setCustomer(customer);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderRequest.OrderLineInput line : request.items()) {
            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + line.productId()));

            if (!product.getStore().getId().equals(store.getId())) {
                throw new BusinessRuleException("Product does not belong to the selected store: " + product.getSku());
            }
            if (!product.isActive()) {
                throw new BusinessRuleException("Product is inactive and cannot be ordered: " + product.getSku());
            }
            if (product.getStockQuantity() < line.quantity()) {
                throw new ConflictException("Insufficient stock for product " + product.getSku()
                        + " (available: " + product.getStockQuantity() + ", requested: " + line.quantity() + ")");
            }

            product.setStockQuantity(product.getStockQuantity() - line.quantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(line.quantity());
            item.setUnitPrice(product.getPrice());
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(line.quantity()));
            item.setLineTotal(lineTotal);

            order.getItems().add(item);
            total = total.add(lineTotal);
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public CustomerOrder update(Long id, OrderRequest request) {
        CustomerOrder existing = findById(id);
        if (existing.getStatus() == OrderStatus.SHIPPED || existing.getStatus() == OrderStatus.DELIVERED
                || existing.getStatus() == OrderStatus.CANCELLED) {
            throw new ConflictException("Cannot modify order in status: " + existing.getStatus());
        }
        existing.setShippingAddress(request.shippingAddress().trim());
        return orderRepository.save(existing);
    }

    public CustomerOrder updateStatus(Long id, OrderStatus newStatus) {
        CustomerOrder existing = findById(id);
        OrderStatus current = existing.getStatus();

        if (current == OrderStatus.CANCELLED || current == OrderStatus.DELIVERED) {
            throw new ConflictException("Cannot change status of a " + current + " order");
        }
        if (current == newStatus) {
            return existing;
        }
        if (newStatus == OrderStatus.CANCELLED) {
            for (OrderItem item : existing.getItems()) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }
        existing.setStatus(newStatus);
        return orderRepository.save(existing);
    }

    public void delete(Long id) {
        CustomerOrder existing = findById(id);
        if (existing.getStatus() == OrderStatus.SHIPPED || existing.getStatus() == OrderStatus.DELIVERED) {
            throw new ConflictException("Cannot delete an order that has already been shipped or delivered");
        }
        if (existing.getStatus() != OrderStatus.CANCELLED) {
            for (OrderItem item : existing.getItems()) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }
        orderRepository.delete(existing);
    }
}
