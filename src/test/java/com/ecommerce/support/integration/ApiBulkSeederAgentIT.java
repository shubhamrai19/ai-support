package com.ecommerce.support.integration;

import com.ecommerce.support.dto.request.ChatRequest;
import com.ecommerce.support.dto.request.RegisterRequest;
import com.ecommerce.support.dto.response.AuthResponse;
import com.ecommerce.support.repository.ChatHistoryRepository;
import com.ecommerce.support.repository.UserRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * API seeder agent: hits live in-process REST endpoints and inserts ~100 DB records.
 * Run alone: ./gradlew seedViaApi
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("api-seeder")
class ApiBulkSeederAgentIT {

	private static final int USER_COUNT = 70;
	private static final int CHAT_COUNT = 30;

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ChatHistoryRepository chatHistoryRepository;

	@Test
	void seedDatabaseViaApi() {
		long usersBefore = userRepository.count();
		long chatsBefore = chatHistoryRepository.count();

		for (int i = 1; i <= USER_COUNT; i++) {
			ResponseEntity<AuthResponse> response = registerUser("seed-user-" + i + "@api-test.shop", "User " + i);
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getToken()).isNotBlank();
		}

		for (int i = 1; i <= CHAT_COUNT; i++) {
			String email = "seed-chat-" + i + "@api-test.shop";
			ResponseEntity<AuthResponse> registerResponse = registerUser(email, "Chat User " + i);
			assertThat(registerResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

			String token = registerResponse.getBody().getToken();
			ResponseEntity<String> chatResponse = postChat(token, "Where is my order #" + i + "?");
			assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		}

		long usersAfter = userRepository.count();
		long chatsAfter = chatHistoryRepository.count();

		assertThat(usersAfter - usersBefore).isEqualTo(USER_COUNT + CHAT_COUNT);
		assertThat(chatsAfter - chatsBefore).isEqualTo(CHAT_COUNT);

		System.out.printf(
				"API seeder complete: +%d users, +%d chat records (%d total API writes)%n",
				USER_COUNT + CHAT_COUNT,
				CHAT_COUNT,
				USER_COUNT + CHAT_COUNT + CHAT_COUNT);
	}

	private ResponseEntity<AuthResponse> registerUser(String email, String fullName) {
		RegisterRequest request = new RegisterRequest();
		request.setEmail(email);
		request.setPassword("password123");
		request.setFullName(fullName);

		return restTemplate.postForEntity("/api/register", request, AuthResponse.class);
	}

	private ResponseEntity<String> postChat(String token, String message) {
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(token);
		headers.setContentType(MediaType.APPLICATION_JSON);

		ChatRequest body = new ChatRequest();
		body.setMessage(message);

		return restTemplate.postForEntity("/api/chat", new HttpEntity<>(body, headers), String.class);
	}
}
