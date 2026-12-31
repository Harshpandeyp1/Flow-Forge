package com.flowforge.backend.workflow.dto; // Package containing workflow-related DTOs.

import jakarta.validation.constraints.NotBlank; // Prevents null, empty, and whitespace-only values.
import jakarta.validation.constraints.Size; // Restricts the length of input values.

// Defines the information required when creating a workflow.
public record CreateWorkflowRequest(

        @NotBlank(message = "Workflow name is required") // Ensures the workflow name cannot be empty.
        @Size(min = 3, max = 150, message = "Workflow name must contain between 3 and 150 characters") // Restricts the name length.
        String name, // Stores the workflow name.

        @Size(max = 2000, message = "Description cannot exceed 2000 characters") // Restricts description length when provided.
        String description // Stores an optional workflow description.

) {} // Ends the CreateWorkflowRequest record.