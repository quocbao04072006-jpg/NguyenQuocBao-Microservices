package com.example.product_service.repository;
import com.example.product_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    @Query(value = """
            SELECT COALESCE(SUM(i.quantity - i.reserved_quantity), 0)
            FROM inventories i
            JOIN product_variants pv ON pv.id = i.variant_id
            WHERE pv.product_id = :productId AND pv.is_active = 1
            """, nativeQuery = true)
    Integer findAvailableQuantity(@Param("productId") Long productId);

    @Modifying
    @Query(value = """
            UPDATE inventories i
            JOIN product_variants pv ON pv.id = i.variant_id
            SET i.quantity = i.quantity - :quantity
            WHERE pv.product_id = :productId
              AND i.quantity >= :quantity
            LIMIT 1
            """, nativeQuery = true)
    int consumeStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Modifying
    @Query(value = """
            UPDATE inventories i
            JOIN product_variants pv ON pv.id = i.variant_id
            SET i.quantity = i.quantity + :quantity
            WHERE pv.product_id = :productId
            LIMIT 1
            """, nativeQuery = true)
    int restoreStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
