
package com.shopsphere.product.service;

import com.shopsphere.product.dto.ProductRequest;
import com.shopsphere.product.dto.ProductResponse;
import org.springframework.data.domain.Page;
import com.shopsphere.product.dto.StockResponse;
import com.shopsphere.product.enums.ProductStatus;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    Page<ProductResponse> searchProducts(
            String name,
            String category,
            int page,
            int size,
            String sortBy,
            String direction
    );

    StockResponse getStock(Long productId);

    StockResponse addStock(Long productId, Integer quantity);

    StockResponse reduceStock(Long productId, Integer quantity);

    ProductResponse updateProductStatus(Long id, ProductStatus status);
}
