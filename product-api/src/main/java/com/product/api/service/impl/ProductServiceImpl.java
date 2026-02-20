package com.product.api.service.impl;

import com.product.api.dto.ItemRequest;
import com.product.api.dto.ItemResponse;
import com.product.api.dto.ProductRequest;
import com.product.api.dto.ProductResponse;
import com.product.api.entity.Item;
import com.product.api.entity.Product;
import com.product.api.exception.ResourceNotFoundException;
import com.product.api.repository.ItemRepository;
import com.product.api.repository.ProductRepository;
import com.product.api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;

   

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(String search, Pageable pageable) {
        Page<Product> products;

        if (search != null && !search.isBlank()) {
           
            products = productRepository.searchByName(search, pageable);
        } else {
           
            products = productRepository.findAll(pageable);
        }

        
        return products.map(this::toResponse);
    }

 

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return toResponseWithItems(product);
    }

    

    @Override
    public ProductResponse createProduct(ProductRequest request, String createdBy) {
        
        Product product = Product.builder()
                .productName(request.getProductName())
                .createdBy(createdBy) // logged-in user's username
                .build();
        
        return toResponse(productRepository.save(product));
    }


    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request, String modifiedBy) {
        Product product = findProductOrThrow(id);

        product.setProductName(request.getProductName());
        product.setModifiedBy(modifiedBy);
        

        return toResponse(productRepository.save(product));
    }


    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", id);
        }
        
        productRepository.deleteById(id);
    }

    

    @Override
    @Transactional(readOnly = true)
    public Page<ItemResponse> getItemsByProductId(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", productId);
        }
        return itemRepository.findByProductId(productId, pageable)
                .map(this::toItemResponse);
    }

    

    @Override
    public ItemResponse addItemToProduct(Long productId, ItemRequest request) {
        Product product = findProductOrThrow(productId);

        Item item = Item.builder()
                .product(product)
                .quantity(request.getQuantity())
                .build();

        return toItemResponse(itemRepository.save(item));
    }


    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .createdBy(product.getCreatedBy())
                .createdOn(product.getCreatedOn())
                .modifiedBy(product.getModifiedBy())
                .modifiedOn(product.getModifiedOn())
                .build();
    }

    
    private ProductResponse toResponseWithItems(Product product) {
        ProductResponse response = toResponse(product);
        response.setItems(
                product.getItems().stream()
                        .map(this::toItemResponse)
                        .collect(Collectors.toList())
        );
        return response;
    }

  
    private ItemResponse toItemResponse(Item item) {
        return ItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .quantity(item.getQuantity())
                .build();
    }
}
