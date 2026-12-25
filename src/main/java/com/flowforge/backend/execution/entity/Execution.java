package com.flowforge.backend.execution.entity;

import com.flowforge.backend.workflow.entity.Workflow;

import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "executions",
        indexes = {
                // Helps retrieve executions belonging to a workflow.
                @Index(name = "idx_execution_workflow", columnList = "workflow_id"),

                // Helps filter executions by their status.
                @Index(name = "idx_execution_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Execution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The workflow definition being executed.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    // Current execution lifecycle status.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ExecutionStatus status = ExecutionStatus.QUEUED;

    // When the execution actually starts.
    private LocalDateTime startedAt;

    // When the execution finishes.
    private LocalDateTime completedAt;

    // Stores the failure reason, if execution fails.
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    // Creation timestamp.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}