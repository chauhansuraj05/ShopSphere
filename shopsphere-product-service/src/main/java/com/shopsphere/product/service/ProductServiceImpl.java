package com.shopsphere.product.service;

import com.shopsphere.product.dto.ProductRequest;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.ProductNotFoundException;
import com.shopsphere.product.mapper.ProductMapper;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.service.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.Set;

import com.shopsphere.product.dto.StockResponse;
import com.shopsphere.product.exception.InsufficientStockException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = productMapper.toEntity(request);

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        productMapper.updateEntity(product, request);

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(
                    "Product not found with id: " + id
            );
        }

        productRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            String name,
            String category,
            int page,
            int size,
            String sortBy,
            String direction) {

        String normalizedName =
                (name == null) ? "" : name.trim();

        String normalizedCategory =
                (category == null) ? "" : category.trim();

        Set<String> allowedSortFields = Set.of(
                "id", "name", "price",
                "stockQuantity", "category", "createdAt"
        );

        String safeSortBy = allowedSortFields.contains(sortBy)
                ? sortBy : "createdAt";

        Sort.Direction sortDirection =
                "desc".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(sortDirection, safeSortBy)
        );

        return productRepository.searchProducts(
                normalizedName,
                normalizedCategory,
                pageable
        ).map(productMapper::toResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public StockResponse getStock(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + productId
                ));

        return new StockResponse(
                product.getId(),
                product.getName(),
                product.getStockQuantity()
        );
    }

    @Override
    @Transactional
    public StockResponse addStock(Long productId, Integer quantity) {
        int updated = productRepository.increaseStock(productId, quantity);

        if (updated == 0) {
            throw new ProductNotFoundException(
                    "Product not found with id: " + productId
            );
        }

        return getStock(productId);
    }

    @Override
    @Transactional
    public StockResponse reduceStock(Long productId, Integer quantity) {
        int updated = productRepository.decreaseStock(productId, quantity);

        if (updated == 0) {
            if (!productRepository.existsById(productId)) {
                throw new ProductNotFoundException(
                        "Product not found with id: " + productId
                );
            }

            throw new InsufficientStockException(
                    "Insufficient stock for product id: " + productId
            );
        }

        return getStock(productId);
    }

    @Override
    @Transactional
    public ProductResponse updateProductStatus(
            Long id, ProductStatus status) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        product.setStatus(status);

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

}
