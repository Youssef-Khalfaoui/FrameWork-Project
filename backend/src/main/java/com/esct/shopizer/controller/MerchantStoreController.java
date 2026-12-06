package com.esct.shopizer.controller;

import com.esct.shopizer.model.Category;
import com.esct.shopizer.model.Customer;
import com.esct.shopizer.model.CustomerOrder;
import com.esct.shopizer.model.MerchantStore;
import com.esct.shopizer.model.Product;
import com.esct.shopizer.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stores")
public class MerchantStoreController {

    private final MerchantStoreService storeService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final CustomerService customerService;
    private final CustomerOrderService orderService;

    public MerchantStoreController(
            MerchantStoreService storeService,
            CategoryService categoryService,
            ProductService productService,
            CustomerService customerService,
            CustomerOrderService orderService) {
        this.storeService = storeService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<MerchantStore>> getAll() {
        return ResponseEntity.ok(storeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MerchantStore> getById(@PathVariable Long id) {
        return ResponseEntity.ok(storeService.findById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<MerchantStore>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(storeService.search(name, active));
    }

    @GetMapping("/{storeId}/categories")
    public ResponseEntity<List<Category>> getStoreCategories(@PathVariable Long storeId) {
        return ResponseEntity.ok(categoryService.findByStoreId(storeId));
    }

    @GetMapping("/{storeId}/products")
    public ResponseEntity<List<Product>> getStoreProducts(@PathVariable Long storeId) {
        return ResponseEntity.ok(productService.findByStoreId(storeId));
    }

    @GetMapping("/{storeId}/customers")
    public ResponseEntity<List<Customer>> getStoreCustomers(@PathVariable Long storeId) {
        return ResponseEntity.ok(customerService.findByStoreId(storeId));
    }

    @GetMapping("/{storeId}/orders")
    public ResponseEntity<List<CustomerOrder>> getStoreOrders(@PathVariable Long storeId) {
        return ResponseEntity.ok(orderService.findByStoreId(storeId));
    }

    @PostMapping
    public ResponseEntity<MerchantStore> create(@Valid @RequestBody MerchantStore store) {
        return ResponseEntity.status(HttpStatus.CREATED).body(storeService.create(store));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MerchantStore> update(@PathVariable Long id, @Valid @RequestBody MerchantStore store) {
        return ResponseEntity.ok(storeService.update(id, store));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        storeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
