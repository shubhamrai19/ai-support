package com.ecommerce.support.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ChatResponse {

	private final String reply;
	private final String sessionId;
	private final Instant timestamp;
}
