package com.flowforge.backend.dashboard.dto;

import com.flowforge.backend.workflow.entity.WorkflowStatus;

import java.time.LocalDateTime;
//A record is useful for DTOs because it automatically generates:
//- Constructor
//- Getters (accessor methods)
//- equals()
//- hashCode()
//- toString()
// Represents a simplified workflow displayed in the recent-workflows section.
public record RecentWorkflowResponse(

        Long id,

        String name,

        String description,

        WorkflowStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}