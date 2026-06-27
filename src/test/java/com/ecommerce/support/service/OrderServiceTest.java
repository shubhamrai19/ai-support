package com.ecommerce.support.service;

import com.ecommerce.support.exception.ResourceNotFoundException;
import com.ecommerce.support.mapper.EntityMapper;
import com.ecommerce.support.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private EntityMapper entityMapper;

	@InjectMocks
	private OrderService orderService;

	@Test
	void getOrderForUserThrowsWhenOrderNotFound() {
		when(orderRepository.findByIdAndUserIdWithItems(99L, 1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> orderService.getOrderForUser(1L, 99L))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void getOrderForUserThrowsWhenUserDoesNotOwnOrder() {
		when(orderRepository.findByIdAndUserIdWithItems(1L, 1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> orderService.getOrderForUser(1L, 1L))
				.isInstanceOf(ResourceNotFoundException.class);
	}
}
