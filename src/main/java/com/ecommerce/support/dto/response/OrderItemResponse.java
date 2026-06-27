package com.ecommerce.support.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class OrderItemResponse {

	private final Long productId;
	private final String productName;
	private final String category;
	private final Integer quantity;
	private final BigDecimal unitPrice;
}
