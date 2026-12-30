package com.flowforge.backend.auth.entity;



import com.flowforge.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Store only the SHA-256 hash, never the original refresh token.
    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    // Multiple refresh tokens can belong to one user.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // Revoked tokens cannot be used again.
    @Column(nullable = false)
    private boolean revoked;

    // Set when revoked by rotation so concurrent refresh races don't wipe the new cookie.
    private LocalDateTime replacedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
