package com.payflow.auth.auth;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.payflow.auth.auth.dto.AuthResponse;
import com.payflow.auth.auth.dto.LoginRequest;
import com.payflow.auth.auth.dto.RegisterRequest;
import com.payflow.auth.auth.dto.UserResponse;
import com.payflow.auth.common.ApiException;
import com.payflow.auth.security.JwtProperties;
import com.payflow.auth.security.JwtService;
import com.payflow.auth.user.Role;
import com.payflow.auth.user.User;
import com.payflow.auth.user.UserRepository;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    private final String dummyHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, JwtProperties jwtProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw emailTaken();
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password()),
                request.firstName().trim(),
                request.lastName().trim(),
                Role.USER
        );

        User saved;
        try {
            saved = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            if (isEmailUniqueViolation(e)) {
                throw emailTaken();
            }
            throw e;
        }

        return issueTokens(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        Optional<User> user = userRepository.findByEmail(email);

        String hashToCheck = user.map(User::getPassword).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hashToCheck);

        if (user.isEmpty() || !passwordMatches) {
            throw new ApiException.Unauthorized(INVALID_CREDENTIALS);
        }

        return issueTokens(user.get());
    }

    /**
     * The logged-in user's current details, read fresh from the database.
     */
    @Transactional(readOnly = true)
    public UserResponse currentUser(UUID userId) {
        return userRepository.findById(userId)
            .map(UserResponse::from)
            // The token is still valid, but the account was deleted after it was issued
            .orElseThrow(() -> new ApiException.NotFound("User not found"));
    }

    private AuthResponse issueTokens(User user) {
        return AuthResponse.bearer(
                jwtService.generateAccessToken(user),
                jwtProperties.accessTokenTtl().toSeconds(),
                UserResponse.from(user)
        );
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean isEmailUniqueViolation(DataIntegrityViolationException e) {
        String message = e.getMostSpecificCause().getMessage();
        return message != null && message.contains("uk_users_email");
    }

    private static ApiException emailTaken() {
        return new ApiException.Conflict("Email is already registered");
    }
}
