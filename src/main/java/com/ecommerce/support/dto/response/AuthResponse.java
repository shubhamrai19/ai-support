package com.ecommerce.support.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

	private final String token;
	private final long expiresIn;
	private final String email;
	private final String fullName;
}
