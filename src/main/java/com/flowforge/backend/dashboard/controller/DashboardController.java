package com.flowforge.backend.dashboard.controller;

import com.flowforge.backend.common.response.ApiResponse;
import com.flowforge.backend.dashboard.dto.DashboardOverviewResponse;
import com.flowforge.backend.dashboard.service.DashboardService;
import com.flowforge.backend.user.entity.User;
import com.flowforge.backend.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<DashboardOverviewResponse>> getOverview(

            // Spring Security provides the validated JWT here.
            @AuthenticationPrincipal Jwt jwt

    ) {

        // Extract the email from the JWT subject.
        String email = jwt.getSubject();

        // Retrieve the authenticated user from the database.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user not found"
                ));

        // Use the authenticated user's database ID.
        Long userId = user.getId();

        // Retrieve dashboard information for this user.
        DashboardOverviewResponse dashboard =
                dashboardService.getOverview(userId);

        // Return a consistent API response.
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Dashboard data retrieved successfully",
                        dashboard
                )
        );
    }
}