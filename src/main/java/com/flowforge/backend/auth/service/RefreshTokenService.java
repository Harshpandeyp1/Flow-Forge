package com.flowforge.backend.auth.service;

import com.flowforge.backend.auth.entity.RefreshToken;
import com.flowforge.backend.auth.repository.RefreshTokenRepository;
import com.flowforge.backend.user.entity.User;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final long ROTATION_RACE_GRACE_SECONDS = 10;

    private final RefreshTokenRepository refreshTokenRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpirationSeconds;

    // Generates a cryptographically random refresh token.
    private String generateRawToken() {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // SHA-256 ensures that a database leak does not expose usable tokens.
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to hash refresh token",
                    exception
            );
        }
    }

    // Creates and stores a new refresh token.
    @Transactional
    public String createRefreshToken(User user) {

        String rawToken = generateRawToken();

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(hashToken(rawToken))
                .user(user)
                .expiresAt(
                        LocalDateTime.now()
                                .plusSeconds(refreshExpirationSeconds)
                )
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        // Return the original token only to the client.
        return rawToken;
    }

    // Validates the old token, revokes it and creates a replacement.
    @Transactional
    public RotatedToken rotateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);
        LocalDateTime now = LocalDateTime.now();

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token"
                ));

        if (oldToken.getExpiresAt().isBefore(now)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token is expired"
            );
        }

        if (oldToken.isRevoked()) {
            if (oldToken.getReplacedAt() != null
                    && oldToken.getReplacedAt().isAfter(now.minusSeconds(ROTATION_RACE_GRACE_SECONDS))) {
                throw new ConcurrentRefreshException();
            }

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token is revoked"
            );
        }

        // Prevent the old refresh token from being reused.
        oldToken.setRevoked(true);
        oldToken.setReplacedAt(now);

        // Issue a replacement token for the same user.
        String newToken = createRefreshToken(oldToken.getUser());

        return new RotatedToken(oldToken.getUser(), newToken);
    }

    // Logout invalidates the supplied refresh token.
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .ifPresent(token -> token.setRevoked(true));
    }

    public long getRefreshExpirationSeconds() {
        return refreshExpirationSeconds;
    }

    public record RotatedToken(User user, String refreshToken) {}

    public static class ConcurrentRefreshException extends ResponseStatusException {
        public ConcurrentRefreshException() {
            super(HttpStatus.CONFLICT, "Refresh token was just rotated by a concurrent request");
        }
    }
}
