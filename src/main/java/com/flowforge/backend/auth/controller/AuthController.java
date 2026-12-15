package com.flowforge.backend.auth.controller;


import com.flowforge.backend.auth.dto.AuthResponse;
import com.flowforge.backend.auth.dto.LoginRequest;
import com.flowforge.backend.auth.dto.RefreshTokenRequest;
import com.flowforge.backend.auth.service.AuthService;
import com.flowforge.backend.auth.service.RefreshTokenService;
import com.flowforge.backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Login successful",
                        response
                )
        );
    }
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>>refresh(
            @Valid @RequestBody RefreshTokenRequest request
            ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Token refreshed succesfully",
                        authService.refresh(request.refreshToken())
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        refreshTokenService.revokeRefreshToken(
                request.refreshToken()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Logged out successfully",
                        null
                )
        );
    }
}