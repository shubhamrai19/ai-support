package com.ecommerce.support.service;

import com.ecommerce.support.dto.response.ProductResponse;
import com.ecommerce.support.mapper.EntityMapper;
import com.ecommerce.support.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository productRepository;
	private final EntityMapper entityMapper;

	@Transactional(readOnly = true)
	public List<ProductResponse> getProducts(String category, BigDecimal maxPrice) {
		List<ProductResponse> products;
		if (category != null || maxPrice != null) {
			products = entityMapper.toProductResponses(
					productRepository.searchProducts(category, maxPrice));
		} else {
			products = entityMapper.toProductResponses(productRepository.findAll());
		}
		return products;
	}
}
