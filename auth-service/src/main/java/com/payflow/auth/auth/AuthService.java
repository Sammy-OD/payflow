package com.payflow.auth.auth;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.payflow.auth.auth.dto.RegisterRequest;
import com.payflow.auth.auth.dto.UserResponse;
import com.payflow.auth.common.ApiException;
import com.payflow.auth.user.Role;
import com.payflow.auth.user.User;
import com.payflow.auth.user.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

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
            throw emailTaken();
        }

        return  UserResponse.from(saved);
    }

    private static ApiException emailTaken() {
        return new ApiException.Conflict("Email is already registered");
    }
}