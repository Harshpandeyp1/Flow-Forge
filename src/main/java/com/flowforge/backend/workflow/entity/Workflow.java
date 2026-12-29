package com.flowforge.backend.workflow.entity;

import com.flowforge.backend.user.entity.User;

import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "workflows",
        indexes = {
                // Helps retrieve workflows belonging to a particular user.
                @Index(name = "idx_workflow_user", columnList = "user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Workflow {

    // Primary key: MySQL generates the ID automatically.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Name displayed in the FlowForge dashboard.
    @Column(nullable = false, length = 150)
    private String name;

    // Optional explanation of what this workflow does.
    @Column(columnDefinition = "TEXT")
    private String description;

    // Store enum names such as DRAFT and ACTIVE in MySQL.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private WorkflowStatus status = WorkflowStatus.DRAFT;

    // Each workflow belongs to one user.
    // Many workflows can belong to the same user.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Automatically assigned when the workflow is created.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Updated whenever the workflow changes.
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}