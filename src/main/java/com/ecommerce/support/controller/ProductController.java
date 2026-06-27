package com.ecommerce.support.controller;

import com.ecommerce.support.dto.response.ProductResponse;
import com.ecommerce.support.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public List<ProductResponse> getProducts(
			@RequestParam(required = false) String category,
			@RequestParam(required = false) BigDecimal maxPrice) {
		return productService.getProducts(category, maxPrice);
	}
}
