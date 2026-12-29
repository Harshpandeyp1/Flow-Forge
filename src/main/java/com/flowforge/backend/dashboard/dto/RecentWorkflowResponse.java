package com.flowforge.backend.dashboard.dto;

import com.flowforge.backend.workflow.entity.WorkflowStatus;

import java.time.LocalDateTime;

// Represents a simplified workflow displayed in the recent-workflows section.
public record RecentWorkflowResponse(

        Long id,

        String name,

        String description,

        WorkflowStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}