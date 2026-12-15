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

    // Authenticates the user and issues both tokens.
    @Transactional
    public AuthResponse login(LoginRequest request) {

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

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    // Exchanges a valid refresh token for a new token pair.
    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {

        RefreshTokenService.RotatedToken rotated =
                refreshTokenService.rotateRefreshToken(rawRefreshToken);

        User user = rotated.user();

        String accessToken = jwtService.generateToken(user);

        return buildAuthResponse(
                user,
                accessToken,
                rotated.refreshToken()
        );
    }

    private AuthResponse buildAuthResponse(
            User user,
            String accessToken,
            String refreshToken
    ) {

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                expirationSeconds,
                refreshTokenService.getRefreshExpirationSeconds(),
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}