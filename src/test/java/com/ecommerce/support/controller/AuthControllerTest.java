package com.ecommerce.support.controller;

import com.ecommerce.support.dto.response.AuthResponse;
import com.ecommerce.support.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

	private MockMvc mockMvc;

	@Mock
	private AuthService authService;

	@InjectMocks
	private AuthController authController;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
	}

	@Test
	void registerReturnsCreated() throws Exception {
		when(authService.register(any())).thenReturn(AuthResponse.builder()
				.token("jwt-token")
				.expiresIn(3600000L)
				.email("user@shop.com")
				.fullName("User")
				.build());

		mockMvc.perform(post("/api/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new RegisterPayload(
								"user@shop.com", "password123", "User"))))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.token").value("jwt-token"));
	}

	private record RegisterPayload(String email, String password, String fullName) {
	}
}
