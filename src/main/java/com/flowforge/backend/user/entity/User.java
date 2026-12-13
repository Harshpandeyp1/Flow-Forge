package com.flowforge.backend.user.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    // Primary key of the users table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User's full name
    @Column(nullable = false, length = 100)
    private String name;

    // Email must be unique for every user
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Stores BCrypt-hashed password, never plain text
    @Column(nullable = false)
    private String password;

    // Records when the account was created
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Automatically set creation time before inserting into database
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}