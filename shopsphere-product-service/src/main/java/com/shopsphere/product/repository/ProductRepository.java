
package com.shopsphere.product.repository;

import com.shopsphere.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
    SELECT p FROM Product p
    WHERE (:name = '' OR
           LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
    AND (:category = '' OR
         LOWER(p.category) = LOWER(:category))
""")
    Page<Product> searchProducts(
            @Param("name") String name,
            @Param("category") String category,
            Pageable pageable
    );


    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
    UPDATE Product p
    SET p.stockQuantity = p.stockQuantity + :quantity
    WHERE p.id = :productId
""")
    int increaseStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
    UPDATE Product p
    SET p.stockQuantity = p.stockQuantity - :quantity
    WHERE p.id = :productId
    AND p.stockQuantity >= :quantity
""")
    int decreaseStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );

}
