package com.skillnova.auth.service;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.skillnova.auth.dto.AuthResponse;
import com.skillnova.auth.dto.LoginRequest;
import com.skillnova.auth.dto.RegisterRequest;
import com.skillnova.auth.entity.User;
import com.skillnova.auth.exception.EmailAlreadyExistsException;
import com.skillnova.auth.exception.InvalidPasswordException;
import com.skillnova.auth.exception.UserNotFoundException;
import com.skillnova.auth.repository.UserRepository;
import com.skillnova.config.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {

        // Step 1 - check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        // Step 2 - hash the password
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // Step 3 - build User object
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(hashedPassword)
                .role(request.getRole())
                .build();

        // Step 4 - save user to DB
        userRepository.save(user);

        // Step 5 - generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());

        // Step 6 - return AuthResponse
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {

        // Step 1 - find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // Step 2 - verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Invalid password");
        }

        // Step 3 - generate token
        String token = jwtUtil.generateToken(user.getEmail());

        // Step 4 - return AuthResponse
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}

