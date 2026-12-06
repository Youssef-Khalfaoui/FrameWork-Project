package com.esct.shopizer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShopizerApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListSeededStoresAndReturn404ForMissingStore() throws Exception {
        mockMvc.perform(get("/api/v1/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("KESTREL-EU"));

        mockMvc.perform(get("/api/v1/stores/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldEnforceValidationAndConflictRulesOnProducts() throws Exception {
        // 400 Bad Request on negative price
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "SKU-INVALID",
                                  "name": "Bad Product",
                                  "price": -5.00,
                                  "stockQuantity": 1,
                                  "storeId": 1
                                }
                                """))
                .andExpect(status().isBadRequest());

        // 409 Conflict on duplicate SKU
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "LAP-APP-MBP14",
                                  "name": "Duplicate SKU",
                                  "price": 100.00,
                                  "stockQuantity": 5,
                                  "storeId": 1
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldCreateOrderAndEnforceStockAndStatusTransitions() throws Exception {
        // 409 Conflict when requesting more stock than available
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shippingAddress": "18 Avenue Habib Bourguiba, Tunis",
                                  "storeId": 1,
                                  "customerId": 1,
                                  "items": [{ "productId": 2, "quantity": 999 }]
                                }
                                """))
                .andExpect(status().isConflict());

        // 201 Created for valid order
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNumber": "ORD-TEST-9001",
                                  "shippingAddress": "18 Avenue Habib Bourguiba, Tunis",
                                  "storeId": 1,
                                  "customerId": 1,
                                  "items": [{ "productId": 6, "quantity": 1 }]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value("ORD-TEST-9001"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        // 200 OK for dashboard summary
        mockMvc.perform(get("/api/v1/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStores").value(3));
    }
}
