package com.ecommerce.support.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductResponse {

	private final Long id;
	private final String name;
	private final String description;
	private final String category;
	private final BigDecimal price;
	private final Integer stock;
}
