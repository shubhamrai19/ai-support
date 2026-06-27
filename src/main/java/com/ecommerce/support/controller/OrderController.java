package com.ecommerce.support.controller;

import com.ecommerce.support.dto.response.OrderResponse;
import com.ecommerce.support.security.SecurityUtils;
import com.ecommerce.support.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@GetMapping
	public List<OrderResponse> getOrders() {
		return orderService.getOrdersForUser(SecurityUtils.getCurrentUserId());
	}

	@GetMapping("/{id}")
	public OrderResponse getOrder(@PathVariable Long id) {
		return orderService.getOrderForUser(SecurityUtils.getCurrentUserId(), id);
	}
}
