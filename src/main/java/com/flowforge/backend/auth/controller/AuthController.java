package com.flowforge.backend.auth.controller;

import com.flowforge.backend.auth.dto.AuthResponse;
import com.flowforge.backend.auth.dto.LoginRequest;
import com.flowforge.backend.auth.service.AuthService;
import com.flowforge.backend.auth.service.RefreshTokenService;
import com.flowforge.backend.common.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpirationSeconds;

    // Set Secure=true in production when using HTTPS.
    @Value("${app.cookie.secure:false}")
    private boolean secureCookie;

    private static final String REFRESH_COOKIE = "flowforge_refresh";

    // Creates the refresh token cookie.
    private ResponseCookie createRefreshCookie(String token) {

        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(secureCookie)
                .path("/api/auth")
                .sameSite("Lax")
                .maxAge(refreshExpirationSeconds)
                .build();
    }

    // Clears the refresh token cookie.
    private ResponseCookie clearRefreshCookie() {

        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(secureCookie)
                .path("/api/auth")
                .sameSite("Lax")
                .maxAge(0)
                .build();
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {

        AuthService.AuthResult result = authService.login(request);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(result.refreshToken()).toString()
                )
                .body(ApiResponse.success(
                        "Login successful",
                        result.response()
                ));
    }

    // POST /api/auth/refresh
    // Browser automatically sends the HttpOnly cookie.
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @CookieValue(
                    name = REFRESH_COOKIE,
                    required = false
            ) String refreshToken
    ) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401)
                    .header(
                            HttpHeaders.SET_COOKIE,
                            clearRefreshCookie().toString()
                    )
                    .body(ApiResponse.failure("Refresh token is missing"));
        }

        try {

            AuthService.AuthResult result =
                    authService.refresh(refreshToken);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.SET_COOKIE,
                            createRefreshCookie(result.refreshToken()).toString()
                    )
                    .body(ApiResponse.success(
                            "Token refreshed successfully",
                            result.response()
                    ));

        } catch (RefreshTokenService.ConcurrentRefreshException exception) {

            // Do not clear the refresh cookie: a concurrent request already rotated it.
            return ResponseEntity.status(exception.getStatusCode())
                    .body(ApiResponse.failure("Session refresh already in progress"));

        } catch (org.springframework.web.server.ResponseStatusException exception) {

            // Clear invalid or expired cookies.
            return ResponseEntity.status(exception.getStatusCode())
                    .header(
                            HttpHeaders.SET_COOKIE,
                            clearRefreshCookie().toString()
                    )
                    .body(ApiResponse.failure("Invalid or expired refresh token"));
        }
    }

    // POST /api/auth/logout
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(
                    name = REFRESH_COOKIE,
                    required = false
            ) String refreshToken
    ) {

        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenService.revokeRefreshToken(refreshToken);
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearRefreshCookie().toString()
                )
                .body(ApiResponse.success(
                        "Logged out successfully",
                        null
                ));
    }
}
