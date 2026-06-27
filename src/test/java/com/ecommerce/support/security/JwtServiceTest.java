package com.ecommerce.support.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

	private JwtService jwtService;

	@BeforeEach
	void setUp() {
		jwtService = new JwtService(
				"test-secret-key-for-unit-tests-must-be-long-enough-256bits",
				3600000L);
	}

	@Test
	void generatesAndValidatesToken() {
		UserDetails user = User.withUsername("user@example.com")
				.password("secret")
				.roles("USER")
				.build();

		String token = jwtService.generateToken(user);

		assertThat(token).isNotBlank();
		assertThat(jwtService.extractUsername(token)).isEqualTo("user@example.com");
		assertThat(jwtService.isTokenValid(token, user)).isTrue();
	}
}
