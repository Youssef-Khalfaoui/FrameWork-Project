package com.esct.shopizer.service;

import com.esct.shopizer.dto.OrderItemRequest;
import com.esct.shopizer.exception.BusinessRuleException;
import com.esct.shopizer.exception.ConflictException;
import com.esct.shopizer.exception.ResourceNotFoundException;
import com.esct.shopizer.model.CustomerOrder;
import com.esct.shopizer.model.OrderItem;
import com.esct.shopizer.model.OrderStatus;
import com.esct.shopizer.model.Product;
import com.esct.shopizer.repository.CustomerOrderRepository;
import com.esct.shopizer.repository.OrderItemRepository;
import com.esct.shopizer.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderItemService(
            OrderItemRepository orderItemRepository,
            CustomerOrderRepository orderRepository,
            ProductRepository productRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderItem> findAll() {
        return orderItemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public OrderItem findById(Long id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<OrderItem> findByOrderId(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        return orderItemRepository.findByOrderId(orderId);
    }

    public OrderItem create(OrderItemRequest request) {
        CustomerOrder order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.orderId()));
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ConflictException("Cannot add items to order in status: " + order.getStatus());
        }
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.productId()));
        if (!product.getStore().getId().equals(order.getStore().getId())) {
            throw new BusinessRuleException("Product does not belong to the order's store");
        }
        if (!product.isActive()) {
            throw new BusinessRuleException("Cannot add inactive product: " + product.getSku());
        }
        if (product.getStockQuantity() < request.quantity()) {
            throw new ConflictException("Insufficient stock for product " + product.getSku());
        }

        product.setStockQuantity(product.getStockQuantity() - request.quantity());
        productRepository.save(product);

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProduct(product);
        item.setQuantity(request.quantity());
        item.setUnitPrice(product.getPrice());
        item.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(request.quantity())));
        OrderItem saved = orderItemRepository.save(item);

        recalculateOrderTotal(order);
        return saved;
    }

    public OrderItem update(Long id, OrderItemRequest request) {
        OrderItem existing = findById(id);
        CustomerOrder order = existing.getOrder();
        if (!order.getId().equals(request.orderId())) {
            throw new BusinessRuleException("Cannot move an order item to a different order");
        }
        if (!existing.getProduct().getId().equals(request.productId())) {
            throw new BusinessRuleException("Cannot change the product of an existing order item");
        }
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ConflictException("Cannot update items of order in status: " + order.getStatus());
        }

        Product product = existing.getProduct();
        int delta = request.quantity() - existing.getQuantity();
        if (delta > 0 && !product.isActive()) {
            throw new BusinessRuleException("Cannot increase quantity for inactive product: " + product.getSku());
        }
        if (delta > 0 && product.getStockQuantity() < delta) {
            throw new ConflictException("Insufficient stock for product " + product.getSku());
        }
        product.setStockQuantity(product.getStockQuantity() - delta);
        productRepository.save(product);

        existing.setQuantity(request.quantity());
        existing.setLineTotal(existing.getUnitPrice().multiply(BigDecimal.valueOf(request.quantity())));
        OrderItem saved = orderItemRepository.save(existing);

        recalculateOrderTotal(order);
        return saved;
    }

    public void delete(Long id) {
        OrderItem existing = findById(id);
        CustomerOrder order = existing.getOrder();
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ConflictException("Cannot remove items from order in status: " + order.getStatus());
        }

        Product product = existing.getProduct();
        product.setStockQuantity(product.getStockQuantity() + existing.getQuantity());
        productRepository.save(product);

        order.getItems().remove(existing);
        orderItemRepository.delete(existing);
        recalculateOrderTotal(order);
    }

    private void recalculateOrderTotal(CustomerOrder order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        BigDecimal total = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        orderRepository.save(order);
    }
}
