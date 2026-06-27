package com.ecommerce.support.service;

import com.ecommerce.support.dto.request.LoginRequest;
import com.ecommerce.support.dto.request.RegisterRequest;
import com.ecommerce.support.dto.response.AuthResponse;
import com.ecommerce.support.entity.User;
import com.ecommerce.support.exception.ConflictException;
import com.ecommerce.support.exception.UnauthorizedException;
import com.ecommerce.support.repository.UserRepository;
import com.ecommerce.support.security.JwtService;
import com.ecommerce.support.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new ConflictException("Email is already registered");
		}

		User user = User.builder()
				.email(request.getEmail())
				.passwordHash(passwordEncoder.encode(request.getPassword()))
				.fullName(request.getFullName())
				.createdAt(Instant.now())
				.build();

		userRepository.save(user);
		UserPrincipal principal = new UserPrincipal(user);
		String token = jwtService.generateToken(principal);

		return AuthResponse.builder()
				.token(token)
				.expiresIn(jwtService.getExpirationMs())
				.email(user.getEmail())
				.fullName(user.getFullName())
				.build();
	}

	public AuthResponse login(LoginRequest request) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
			UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
			String token = jwtService.generateToken(principal);

			return AuthResponse.builder()
					.token(token)
					.expiresIn(jwtService.getExpirationMs())
					.email(principal.getUser().getEmail())
					.fullName(principal.getUser().getFullName())
					.build();
		} catch (Exception ex) {
			throw new UnauthorizedException("Invalid email or password");
		}
	}
}
