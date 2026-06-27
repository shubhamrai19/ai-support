package com.ecommerce.support.repository;

import com.ecommerce.support.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByCategoryIgnoreCase(String category);

	@Query("""
			SELECT p FROM Product p
			WHERE (:category IS NULL OR LOWER(p.category) = LOWER(:category))
			AND (:maxPrice IS NULL OR p.price <= :maxPrice)
			ORDER BY p.price ASC
			""")
	List<Product> searchProducts(@Param("category") String category, @Param("maxPrice") BigDecimal maxPrice);
}
