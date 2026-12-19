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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.jwt.expiration}")
    private long expirationSeconds;

    // Authenticates the user and creates both tokens.
    @Transactional
    public AuthResult login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String accessToken = jwtService.generateToken(user);

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        return buildAuthResult(user, accessToken, refreshToken);
    }

    // Rotates the refresh token and generates a new access token.
    @Transactional
    public AuthResult refresh(String rawRefreshToken) {

        RefreshTokenService.RotatedToken rotated =
                refreshTokenService.rotateRefreshToken(rawRefreshToken);

        User user = rotated.user();

        String accessToken = jwtService.generateToken(user);

        return buildAuthResult(
                user,
                accessToken,
                rotated.refreshToken()
        );
    }

    private AuthResult buildAuthResult(
            User user,
            String accessToken,
            String refreshToken
    ) {

        AuthResponse response = new AuthResponse(
                accessToken,
                "Bearer",
                expirationSeconds,
                user.getId(),
                user.getName(),
                user.getEmail()
        );

        // Internal result: refresh token never enters JSON response.
        return new AuthResult(response, refreshToken);
    }

    public record AuthResult(
            AuthResponse response,
            String refreshToken
    ) {
    }
}