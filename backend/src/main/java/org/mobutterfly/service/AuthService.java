package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.model.User;
import org.mobutterfly.repository.UserRepository;
import org.mobutterfly.security.JwtUtil;
import org.mobutterfly.web.dto.AuthResponse;
import org.mobutterfly.web.dto.LoginRequest;
import org.mobutterfly.web.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for user authentication (register, login).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Register a new user.
     *
     * @param request The registration request
     * @return Authentication response with JWT token
     * @throws IllegalArgumentException if email is already taken
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email is already taken
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Create new user
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        user = userRepository.save(user);
        log.info("Registered new user: {} ({})", user.getEmail(), user.getId());

        // Generate token
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .token(token)
                .tokenType("Bearer")
                .build();
    }

    /**
     * Authenticate a user and return a JWT token.
     *
     * @param request The login request
     * @return Authentication response with JWT token
     * @throws ForbiddenException if credentials are invalid
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ForbiddenException("Invalid email or password"));

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for: {}", request.getEmail());
            throw new ForbiddenException("Invalid email or password");
        }

        log.info("User logged in: {} ({})", user.getEmail(), user.getId());

        // Generate token
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .token(token)
                .tokenType("Bearer")
                .build();
    }
}
