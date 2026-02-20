package com.product.api.service;

import com.product.api.dto.ProductRequest;
import com.product.api.dto.ProductResponse;
import com.product.api.entity.Product;
import com.product.api.exception.ResourceNotFoundException;
import com.product.api.repository.ItemRepository;
import com.product.api.repository.ProductRepository;
import com.product.api.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ✅ ProductServiceTest — Unit Tests
 *
 * @ExtendWith(MockitoExtension.class) → enables Mockito without Spring context.
 *   Tests run FAST because no server/DB is started.
 *
 * @Mock    → creates a fake (mock) repository — doesn't hit the real DB.
 * @InjectMocks → creates real ProductServiceImpl and injects the mocks into it.
 *
 * We test the SERVICE LOGIC ONLY — not the DB, not HTTP layer.
 * "If the repo returns X, does the service return Y correctly?"
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        // Reusable sample product for all tests
        sampleProduct = Product.builder()
                .id(1L)
                .productName("Test Laptop")
                .createdBy("admin")
                .createdOn(LocalDateTime.now())
                .build();
    }

    // ---- GET ALL ----

    @Test
    @DisplayName("getAllProducts: returns page of products when no search term")
    void getAllProducts_noSearch_returnsPage() {
        // Arrange: repository returns a page with one product
        Pageable pageable = PageRequest.of(0, 10);
        when(productRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(sampleProduct)));

        // Act
        Page<ProductResponse> result = productService.getAllProducts(null, pageable);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result.getContent().get(0).getProductName()).isEqualTo("Test Laptop");
        verify(productRepository).findAll(pageable); // confirm repo was called
    }

    @Test
    @DisplayName("getAllProducts: uses search query when search term provided")
    void getAllProducts_withSearch_usesSearchQuery() {
        Pageable pageable = PageRequest.of(0, 10);
        when(productRepository.searchByName("Laptop", pageable))
                .thenReturn(new PageImpl<>(List.of(sampleProduct)));

        Page<ProductResponse> result = productService.getAllProducts("Laptop", pageable);

        assertThat(result).isNotEmpty();
        verify(productRepository).searchByName("Laptop", pageable);
        verify(productRepository, never()).findAll(pageable); // findAll NOT called
    }

    // ---- GET BY ID ----

    @Test
    @DisplayName("getProductById: returns product when valid ID")
    void getProductById_validId_returnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponse result = productService.getProductById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getProductName()).isEqualTo("Test Laptop");
    }

    @Test
    @DisplayName("getProductById: throws ResourceNotFoundException for unknown ID")
    void getProductById_unknownId_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Assert that calling getProductById(99) throws the right exception
        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ---- CREATE ----

    @Test
    @DisplayName("createProduct: saves and returns new product")
    void createProduct_validRequest_returnsCreatedProduct() {
        ProductRequest request = new ProductRequest("New Mouse");
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse result = productService.createProduct(request, "admin");

        assertThat(result).isNotNull();
        verify(productRepository).save(any(Product.class)); // save was called
    }

    // ---- UPDATE ----

    @Test
    @DisplayName("updateProduct: updates name and modifiedBy")
    void updateProduct_validId_returnsUpdatedProduct() {
        Product updated = Product.builder()
                .id(1L).productName("Updated Laptop").createdBy("admin")
                .createdOn(LocalDateTime.now()).modifiedBy("editor").modifiedOn(LocalDateTime.now())
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updated);

        ProductResponse result = productService.updateProduct(1L, new ProductRequest("Updated Laptop"), "editor");

        assertThat(result.getProductName()).isEqualTo("Updated Laptop");
        assertThat(result.getModifiedBy()).isEqualTo("editor");
    }

    @Test
    @DisplayName("updateProduct: throws exception when product not found")
    void updateProduct_unknownId_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateProduct(99L, new ProductRequest("X"), "user"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---- DELETE ----

    @Test
    @DisplayName("deleteProduct: deletes successfully when product exists")
    void deleteProduct_validId_deletesSuccessfully() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        assertThatNoException().isThrownBy(() -> productService.deleteProduct(1L));
        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteProduct: throws exception when product does not exist")
    void deleteProduct_unknownId_throwsException() {
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
