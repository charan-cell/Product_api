package com.product.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.product.api.dto.ProductRequest;
import com.product.api.dto.ProductResponse;
import com.product.api.exception.ResourceNotFoundException;
import com.product.api.security.JwtService;
import com.product.api.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ✅ ProductControllerTest — Controller (Web Layer) Tests
 *
 * @WebMvcTest(ProductController.class) → loads ONLY the web layer.
 *   No real database, no real service. Tests are fast.
 *   Uses MockMvc to simulate HTTP requests.
 *
 * @MockBean → replaces real beans with mocks (no DB, no actual logic)
 *
 * @WithMockUser → simulates a logged-in user so security doesn't block tests.
 *
 * We test:
 *   - Correct HTTP status codes (200, 201, 400, 403, 404)
 *   - JSON response structure (success flag, data fields)
 *   - Validation rejections (blank name → 400)
 *   - Role restrictions (USER can't delete → 403)
 */
@WebMvcTest(ProductController.class)
@DisplayName("ProductController Web Layer Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    // These are needed because SecurityConfig pulls them in
    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    // Helper to build a sample response
    private ProductResponse sampleResponse() {
        return ProductResponse.builder()
                .id(1L)
                .productName("Test Laptop")
                .createdBy("admin")
                .createdOn(LocalDateTime.now())
                .build();
    }

    // ---- GET ALL ----

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/v1/products → 200 with paginated results")
    void getAllProducts_returns200WithPage() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of(sampleResponse()));
        when(productService.getAllProducts(isNull(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].productName").value("Test Laptop"));
    }

    // ---- GET BY ID ----

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/v1/products/1 → 200 with product data")
    void getProductById_validId_returns200() throws Exception {
        when(productService.getProductById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.productName").value("Test Laptop"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/v1/products/999 → 404 when not found")
    void getProductById_notFound_returns404() throws Exception {
        when(productService.getProductById(999L))
                .thenThrow(new ResourceNotFoundException("Product", 999L));

        mockMvc.perform(get("/api/v1/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }

    // ---- CREATE ----

    @Test
    @WithMockUser(username = "admin", roles = "USER")
    @DisplayName("POST /api/v1/products → 201 with created product")
    void createProduct_validRequest_returns201() throws Exception {
        ProductRequest request = new ProductRequest("New Laptop");
        when(productService.createProduct(any(), eq("admin"))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Product created successfully"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /api/v1/products with blank name → 400 validation error")
    void createProduct_blankName_returns400() throws Exception {
        ProductRequest request = new ProductRequest(""); // blank = invalid

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.productName").exists());
    }

    // ---- UPDATE ----

    @Test
    @WithMockUser(username = "editor", roles = "USER")
    @DisplayName("PUT /api/v1/products/1 → 200 with updated product")
    void updateProduct_validRequest_returns200() throws Exception {
        ProductRequest request = new ProductRequest("Updated Laptop");
        when(productService.updateProduct(eq(1L), any(), eq("editor"))).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // ---- DELETE ----

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /api/v1/products/1 as ADMIN → 200 success")
    void deleteProduct_adminRole_returns200() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/v1/products/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product deleted successfully"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("DELETE /api/v1/products/1 as USER → 403 Forbidden")
    void deleteProduct_userRole_returns403() throws Exception {
        mockMvc.perform(delete("/api/v1/products/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    // ---- NO AUTH ----

    @Test
    @DisplayName("GET /api/v1/products without token → 401 Unauthorized")
    void getAllProducts_noAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized());
    }
}
