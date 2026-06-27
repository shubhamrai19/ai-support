package com.ecommerce.support.service;

import com.ecommerce.support.ai.CustomerSupportAgent;
import com.ecommerce.support.dto.request.ChatRequest;
import com.ecommerce.support.entity.User;
import com.ecommerce.support.repository.ChatHistoryRepository;
import com.ecommerce.support.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

	@Mock
	private CustomerSupportAgent customerSupportAgent;

	@Mock
	private ChatHistoryRepository chatHistoryRepository;

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private ChatService chatService;

	@Test
	void chatPersistsInteraction() {
		User user = User.builder().id(1L).email("demo@shop.com").build();
		ChatRequest request = new ChatRequest();
		request.setMessage("Where is my order?");

		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(customerSupportAgent.chat(1L, "Where is my order?")).thenReturn("Your order is on the way.");

		var response = chatService.chat(1L, request);

		assertThat(response.getReply()).isEqualTo("Your order is on the way.");
		assertThat(response.getSessionId()).isEqualTo("1");
		verify(customerSupportAgent).chat(eq(1L), eq("Where is my order?"));
		verify(chatHistoryRepository).save(any());
	}
}
