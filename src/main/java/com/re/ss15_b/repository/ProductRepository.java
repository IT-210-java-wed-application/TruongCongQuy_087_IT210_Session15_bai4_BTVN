package com.re.ss15_b.repository;

import com.re.ss15_b.entity.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long> {

    long countByCategoryAndStatus(
            String category,
            String status
    );

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE Product p
        SET p.price =
            p.price - (p.price * :discount / 100)
        WHERE p.category = :category
        AND p.status = 'ACTIVE'
    """)
    int applyDiscountToCategory(
            @Param("category") String category,
            @Param("discount") Double discount
    );
}