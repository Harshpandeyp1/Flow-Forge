package com.flowforge.backend.workflow.dto; // Package containing workflow DTOs.

import com.flowforge.backend.workflow.entity.WorkflowStatus; // Imports the workflow lifecycle status.
import java.time.LocalDateTime; // Represents workflow creation and modification timestamps.

// Defines the information the frontend is allowed to receive about a workflow.
public record WorkflowResponse(

        Long id, // Unique workflow identifier.

        String name, // Workflow name.

        String description, // Workflow description.

        WorkflowStatus status, // Current lifecycle status: DRAFT, ACTIVE, or ARCHIVED.

        LocalDateTime createdAt, // Date and time when the workflow was created.

        LocalDateTime updatedAt // Date and time when the workflow was last updated.

) {} // Ends the WorkflowResponse record.zz