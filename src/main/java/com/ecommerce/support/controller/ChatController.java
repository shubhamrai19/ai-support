package com.ecommerce.support.controller;

import com.ecommerce.support.dto.request.ChatRequest;
import com.ecommerce.support.dto.response.ChatResponse;
import com.ecommerce.support.security.SecurityUtils;
import com.ecommerce.support.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

	private final ChatService chatService;

	@PostMapping
	public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
		return chatService.chat(SecurityUtils.getCurrentUserId(), request);
	}
}
