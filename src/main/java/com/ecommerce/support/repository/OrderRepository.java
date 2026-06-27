package com.ecommerce.support.repository;

import com.ecommerce.support.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

	@Query("""
			SELECT o FROM Order o
			LEFT JOIN FETCH o.items i
			LEFT JOIN FETCH i.product
			WHERE o.user.id = :userId
			ORDER BY o.createdAt DESC
			""")
	List<Order> findByUserIdWithItems(@Param("userId") Long userId);

	@Query("""
			SELECT o FROM Order o
			LEFT JOIN FETCH o.items i
			LEFT JOIN FETCH i.product
			WHERE o.id = :orderId AND o.user.id = :userId
			""")
	Optional<Order> findByIdAndUserIdWithItems(@Param("orderId") Long orderId, @Param("userId") Long userId);
}
