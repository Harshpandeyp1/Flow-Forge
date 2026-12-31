package com.flowforge.backend.workflow.dto; // Package containing workflow DTOs.

import jakarta.validation.constraints.NotBlank; // Ensures required text is provided.
import jakarta.validation.constraints.Size; // Restricts input length.

// Defines the information that can be updated in an existing workflow.
public record UpdateWorkflowRequest(

        @NotBlank(message = "Workflow name is required") // Workflow name must always contain valid text.
        @Size(min = 3, max = 150, message = "Workflow name must contain between 3 and 150 characters") // Restricts workflow name length.
        String name, // New workflow name.

        @Size(max = 2000, message = "Description cannot exceed 2000 characters") // Allows an optional description within the limit.
        String description // New description; null can be used to clear it.

) {} // Ends the UpdateWorkflowRequest record.