package com.ecommerce.support.repository;

import com.ecommerce.support.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {

	List<Faq> findByCategoryIgnoreCase(String category);

	@Query("""
			SELECT f FROM Faq f
			WHERE LOWER(f.question) LIKE LOWER(CONCAT('%', :keyword, '%'))
			OR LOWER(f.answer) LIKE LOWER(CONCAT('%', :keyword, '%'))
			OR LOWER(f.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
			""")
	List<Faq> searchByKeyword(@Param("keyword") String keyword);
}
