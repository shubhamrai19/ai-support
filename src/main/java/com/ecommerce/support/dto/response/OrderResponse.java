package com.ecommerce.support.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class OrderResponse {

	private final Long id;
	private final String status;
	private final BigDecimal totalAmount;
	private final String trackingNumber;
	private final LocalDate expectedDelivery;
	private final Instant createdAt;
	private final List<OrderItemResponse> items;
}
