package com.flowforge.backend.workflow.mapper; // Package containing entity-to-DTO conversion logic.

import com.flowforge.backend.workflow.dto.WorkflowResponse; // Imports the response DTO.
import com.flowforge.backend.workflow.entity.Workflow; // Imports the database entity.
import org.springframework.stereotype.Component; // Allows Spring to manage this mapper as a bean.

// Marks this class as a Spring-managed component.
@Component
public class WorkflowMapper {

    // Converts a Workflow database entity into a WorkflowResponse DTO.
    public WorkflowResponse toResponse(Workflow workflow) {

        // Creates a response containing only the fields needed by the frontend.
        return new WorkflowResponse(

                workflow.getId(), // Copies the workflow ID.

                workflow.getName(), // Copies the workflow name.

                workflow.getDescription(), // Copies the workflow description.

                workflow.getStatus(), // Copies the workflow lifecycle status.

                workflow.getCreatedAt(), // Copies the creation timestamp.

                workflow.getUpdatedAt() // Copies the last modification timestamp.

        ); // Returns the completed response DTO.
    } // Ends the conversion method.

} // Ends the WorkflowMapper class.