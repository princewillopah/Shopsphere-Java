package com.shopsphere.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @Query("""
            SELECT p FROM Product p
            WHERE (:category IS NULL OR lower(p.category) = lower(:category))
              AND (:search   IS NULL OR lower(p.name) LIKE lower(concat('%', :search, '%')))
            ORDER BY p.createdAt DESC
            """)
    List<Product> search(@Param("category") String category, @Param("search") String search);
}
