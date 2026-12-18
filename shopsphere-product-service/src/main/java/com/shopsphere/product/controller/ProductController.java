
package com.shopsphere.product.controller;

import com.shopsphere.product.dto.*;
import com.shopsphere.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(
                productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        return ResponseEntity.ok(
                productService.searchProducts(
                        name, category, page, size, sortBy, direction
                )
        );
    }


    @GetMapping("/{id}/stock")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable Long id) {

        return ResponseEntity.ok(productService.getStock(id));
    }

    @PatchMapping("/{id}/stock/add")
    public ResponseEntity<StockResponse> addStock(
            @PathVariable Long id,
            @Valid @RequestBody StockRequest request) {

        return ResponseEntity.ok(
                productService.addStock(id, request.getQuantity())
        );
    }

    @PatchMapping("/{id}/stock/reduce")
    public ResponseEntity<StockResponse> reduceStock(
            @PathVariable Long id,
            @Valid @RequestBody StockRequest request) {

        return ResponseEntity.ok(
                productService.reduceStock(id, request.getQuantity())
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateProductStatus(
            @PathVariable Long id,
            @Valid @RequestBody ProductStatusRequest request) {

        return ResponseEntity.ok(
                productService.updateProductStatus(
                        id, request.status()
                )
        );
    }

}
