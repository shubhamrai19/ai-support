package com.ecommerce.support.service;

import com.ecommerce.support.dto.request.RegisterRequest;
import com.ecommerce.support.entity.User;
import com.ecommerce.support.exception.ConflictException;
import com.ecommerce.support.repository.UserRepository;
import com.ecommerce.support.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@Mock
	private AuthenticationManager authenticationManager;

	@InjectMocks
	private AuthService authService;

	@Test
	void registerCreatesUserWhenEmailIsAvailable() {
		RegisterRequest request = new RegisterRequest();
		request.setEmail("new@shop.com");
		request.setPassword("password123");
		request.setFullName("New User");

		when(userRepository.existsByEmail("new@shop.com")).thenReturn(false);
		when(passwordEncoder.encode("password123")).thenReturn("hashed");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			ReflectionHelper.setId(user, 10L);
			return user;
		});
		when(jwtService.generateToken(any())).thenReturn("token-123");
		when(jwtService.getExpirationMs()).thenReturn(3600000L);

		var response = authService.register(request);

		assertThat(response.getToken()).isEqualTo("token-123");
		assertThat(response.getEmail()).isEqualTo("new@shop.com");

		ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(captor.capture());
		assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
	}

	@Test
	void registerThrowsWhenEmailExists() {
		RegisterRequest request = new RegisterRequest();
		request.setEmail("demo@shop.com");
		request.setPassword("password123");
		request.setFullName("Demo");

		when(userRepository.existsByEmail("demo@shop.com")).thenReturn(true);

		assertThatThrownBy(() -> authService.register(request))
				.isInstanceOf(ConflictException.class);
	}

	private static final class ReflectionHelper {
		private static void setId(User user, Long id) {
			try {
				var field = User.class.getDeclaredField("id");
				field.setAccessible(true);
				field.set(user, id);
			} catch (ReflectiveOperationException ex) {
				throw new RuntimeException(ex);
			}
		}
	}
}
