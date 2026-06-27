package com.ecommerce.support.service;

import com.ecommerce.support.ai.CustomerSupportAgent;
import com.ecommerce.support.ai.UserContext;
import com.ecommerce.support.dto.request.ChatRequest;
import com.ecommerce.support.dto.response.ChatResponse;
import com.ecommerce.support.entity.ChatHistory;
import com.ecommerce.support.entity.User;
import com.ecommerce.support.repository.ChatHistoryRepository;
import com.ecommerce.support.repository.UserRepository;
import com.ecommerce.support.exception.ChatProcessingException;
import com.ecommerce.support.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

	private final CustomerSupportAgent customerSupportAgent;
	private final ChatHistoryRepository chatHistoryRepository;
	private final UserRepository userRepository;

	@Transactional
	public ChatResponse chat(Long userId, ChatRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		String reply;
		try {
			UserContext.setUserId(userId);
			reply = customerSupportAgent.chat(userId, request.getMessage());
		} catch (ChatProcessingException ex) {
			throw ex;
		} catch (Exception ex) {
			log.error("AI chat failed for user {}", userId, ex);
			throw new ChatProcessingException(resolveChatErrorMessage(ex), ex);
		} finally {
			UserContext.clear();
		}

		Instant timestamp = Instant.now();
		chatHistoryRepository.save(ChatHistory.builder()
				.user(user)
				.userMessage(request.getMessage())
				.aiResponse(reply)
				.createdAt(timestamp)
				.build());

		log.info("Chat interaction logged for user {}", userId);

		return ChatResponse.builder()
				.reply(reply)
				.sessionId(String.valueOf(userId))
				.timestamp(timestamp)
				.build();
	}

	private String resolveChatErrorMessage(Exception ex) {
		Throwable root = ex;
		while (root.getCause() != null) {
			root = root.getCause();
		}
		String message = root.getMessage();
		if (message == null) {
			return "AI chat service is temporarily unavailable. Check GEMINI_API_KEY and try again.";
		}
		String lower = message.toLowerCase();
		if (lower.contains("api key") || lower.contains("api_key") || lower.contains("401") || lower.contains("403")) {
			return "Invalid or unauthorized Gemini API key. Set a valid GEMINI_API_KEY from https://aistudio.google.com/apikey";
		}
		if (lower.contains("redis")) {
			return "Chat memory service unavailable. Ensure Redis is running on port 6379.";
		}
		if (lower.contains("quota") || lower.contains("rate limit") || lower.contains("429")) {
			return "Gemini API rate limit reached. Please try again later.";
		}
		return "AI chat service is temporarily unavailable. Check server logs for details.";
	}
}
