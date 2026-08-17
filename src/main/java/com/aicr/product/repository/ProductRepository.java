package com.aicr.product.repository;

import com.aicr.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySkuCode(String skuCode);

    boolean existsBySkuCode(String skuCode);

    @Query("""
            SELECT p FROM Product p
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.skuCode) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR :status = '' OR p.status = :status)
              AND (:categoryCode IS NULL OR :categoryCode = '' OR p.categoryCode = :categoryCode)
            """)
    Page<Product> search(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("categoryCode") String categoryCode,
            Pageable pageable
    );
}
