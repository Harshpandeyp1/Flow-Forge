package com.flowforge.backend.auth.service;



import com.flowforge.backend.auth.dto.AuthResponse;
import com.flowforge.backend.auth.dto.LoginRequest;
import com.flowforge.backend.user.entity.User;
import com.flowforge.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration}")
    private long expirationSeconds;

    public AuthResponse login(LoginRequest request) {

        // Find the account using the submitted email.
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // Compare the submitted password with the stored BCrypt hash.
        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Generate an access token after successful authentication.
        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                expirationSeconds,
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}