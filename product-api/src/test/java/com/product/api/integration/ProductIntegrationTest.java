package com.product.api.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.product.api.dto.AuthDto;
import com.product.api.dto.ProductRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ✅ ProductIntegrationTest — Full Stack Integration Tests
 *
 * @SpringBootTest       → loads the FULL application context (real Spring, real service, real DB logic)
 * @AutoConfigureMockMvc → sets up MockMvc to send HTTP requests
 * @ActiveProfiles("test")→ uses application-test.properties (H2 in-memory DB, not PostgreSQL)
 *
 * @TestMethodOrder(OrderAnnotation) → tests run in defined @Order
 * This simulates a real user journey:
 *   Register → Login → Create Product → Read → Update → Delete
 *
 * These tests verify that ALL layers (controller → service → repo → DB) work together.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Product API Full Integration Tests")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Shared state across ordered tests
    private static String accessToken;
    private static Long createdProductId;

    // ============================================================
    // STEP 1: Register a new admin user
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("Step 1: Register admin user")
    void step1_registerUser() throws Exception {
        AuthDto.RegisterRequest request = new AuthDto.RegisterRequest(
                "integration_admin", "password123", "ROLE_ADMIN"
        );

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andReturn();

        // Save access token for subsequent tests
        String body = result.getResponse().getContentAsString();
        accessToken = objectMapper.readTree(body).get("data").get("accessToken").asText();
    }

    // ============================================================
    // STEP 2: Login with that user
    // ============================================================

    @Test
    @Order(2)
    @DisplayName("Step 2: Login and get JWT")
    void step2_login() throws Exception {
        AuthDto.LoginRequest request = new AuthDto.LoginRequest("integration_admin", "password123");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        accessToken = objectMapper.readTree(body).get("data").get("accessToken").asText();
    }

    // ============================================================
    // STEP 3: Create a product
    // ============================================================

    @Test
    @Order(3)
    @DisplayName("Step 3: Create a new product")
    void step3_createProduct() throws Exception {
        ProductRequest request = new ProductRequest("Integration Test Laptop");

        MvcResult result = mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.productName").value("Integration Test Laptop"))
                .andExpect(jsonPath("$.data.createdBy").value("integration_admin"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        createdProductId = objectMapper.readTree(body).get("data").get("id").asLong();
    }

    // ============================================================
    // STEP 4: Get all products
    // ============================================================

    @Test
    @Order(4)
    @DisplayName("Step 4: Get all products (paginated)")
    void step4_getAllProducts() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    // ============================================================
    // STEP 5: Get product by ID
    // ============================================================

    @Test
    @Order(5)
    @DisplayName("Step 5: Get product by ID")
    void step5_getProductById() throws Exception {
        mockMvc.perform(get("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(createdProductId))
                .andExpect(jsonPath("$.data.productName").value("Integration Test Laptop"));
    }

    // ============================================================
    // STEP 6: Update the product
    // ============================================================

    @Test
    @Order(6)
    @DisplayName("Step 6: Update the product name")
    void step6_updateProduct() throws Exception {
        ProductRequest request = new ProductRequest("Updated Integration Laptop");

        mockMvc.perform(put("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productName").value("Updated Integration Laptop"))
                .andExpect(jsonPath("$.data.modifiedBy").value("integration_admin"));
    }

    // ============================================================
    // STEP 7: Delete the product
    // ============================================================

    @Test
    @Order(7)
    @DisplayName("Step 7: Delete the product (admin)")
    void step7_deleteProduct() throws Exception {
        mockMvc.perform(delete("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product deleted successfully"));
    }

    // ============================================================
    // STEP 8: Verify deleted product returns 404
    // ============================================================

    @Test
    @Order(8)
    @DisplayName("Step 8: Verify deleted product returns 404")
    void step8_verifyDeleted() throws Exception {
        mockMvc.perform(get("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    // ============================================================
    // STEP 9: Validation test
    // ============================================================

    @Test
    @Order(9)
    @DisplayName("Step 9: Blank product name returns 400")
    void step9_blankProductNameReturns400() throws Exception {
        ProductRequest request = new ProductRequest("");

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.productName").exists());
    }

    // ============================================================
    // STEP 10: No token returns 401
    // ============================================================

    @Test
    @Order(10)
    @DisplayName("Step 10: Request without token returns 401")
    void step10_noTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized());
    }
}
