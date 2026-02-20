package com.product.api.service;

import com.product.api.dto.ItemRequest;
import com.product.api.dto.ItemResponse;
import com.product.api.dto.ProductRequest;
import com.product.api.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {


    Page<ProductResponse> getAllProducts(String search, Pageable pageable);

    
    ProductResponse getProductById(Long id);


    ProductResponse createProduct(ProductRequest request, String createdBy);

    
    ProductResponse updateProduct(Long id, ProductRequest request, String modifiedBy);


    void deleteProduct(Long id);

    
    Page<ItemResponse> getItemsByProductId(Long productId, Pageable pageable);

   
    ItemResponse addItemToProduct(Long productId, ItemRequest request);
}
