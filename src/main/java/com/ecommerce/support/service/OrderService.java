package com.ecommerce.support.service;

import com.ecommerce.support.dto.response.OrderResponse;
import com.ecommerce.support.entity.Order;
import com.ecommerce.support.exception.ResourceNotFoundException;
import com.ecommerce.support.mapper.EntityMapper;
import com.ecommerce.support.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

	private final OrderRepository orderRepository;
	private final EntityMapper entityMapper;

	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersForUser(Long userId) {
		List<Order> orders = orderRepository.findByUserIdWithItems(userId);
		return entityMapper.toOrderResponses(orders);
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderForUser(Long userId, Long orderId) {
		Order order = orderRepository.findByIdAndUserIdWithItems(orderId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found"));

		return entityMapper.toOrderResponse(order);
	}
}
