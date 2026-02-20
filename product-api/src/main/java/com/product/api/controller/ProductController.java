package com.product.api.controller;

import com.product.api.dto.ApiResponse;
import com.product.api.dto.ItemRequest;
import com.product.api.dto.ItemResponse;
import com.product.api.dto.ProductRequest;
import com.product.api.dto.ProductResponse;
import com.product.api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Full CRUD operations for Products and their Items")
public class ProductController {

    private final ProductService productService;

  
    @GetMapping
    @Operation(
        summary = "Get all products",
        description = "Returns a paginated list of products. Optionally filter by name using ?search="
    )
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(
            @Parameter(description = "Search by product name (partial match)")
            @RequestParam(required = false) String search,

            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort field name")
            @RequestParam(defaultValue = "id") String sortBy,

            @Parameter(description = "Sort direction: asc or desc")
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ProductResponse> result = productService.getAllProducts(search, pageable);

        return ResponseEntity.ok(ApiResponse.success(result, "Products retrieved successfully"));
    }

   
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Returns a single product including its items")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(productService.getProductById(id), "Product retrieved successfully")
        );
    }

  
    @PostMapping
    @Operation(summary = "Create a new product", description = "Logged-in user is set as createdBy")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request,
            Authentication authentication  // Spring injects the logged-in user's info
    ) {
        String username = authentication.getName();
        ProductResponse created = productService.createProduct(request, username);
        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(ApiResponse.success(created, "Product created successfully"));
    }

  
    @PutMapping("/{id}")
    @Operation(summary = "Update a product", description = "Updates product name. Logged-in user is set as modifiedBy")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            Authentication authentication
    ) {
        String username = authentication.getName();
        return ResponseEntity.ok(
                ApiResponse.success(productService.updateProduct(id, request, username), "Product updated successfully")
        );
    }

   
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a product", description = "Admin only. Also deletes all associated items.")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product deleted successfully"));
    }

    
    @GetMapping("/{id}/items")
    @Operation(summary = "Get items for a product", description = "Returns paginated items belonging to a product")
    public ResponseEntity<ApiResponse<Page<ItemResponse>>> getProductItems(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
                ApiResponse.success(productService.getItemsByProductId(id, pageable), "Items retrieved successfully")
        );
    }

    
    @PostMapping("/{id}/items")
    @Operation(summary = "Add item to a product")
    public ResponseEntity<ApiResponse<ItemResponse>> addItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(productService.addItemToProduct(id, request), "Item added successfully"));
    }
}
