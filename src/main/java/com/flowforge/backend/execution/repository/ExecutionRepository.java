package com.flowforge.backend.execution.repository;

import com.flowforge.backend.execution.entity.Execution;
import com.flowforge.backend.execution.entity.ExecutionStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExecutionRepository
        extends JpaRepository<Execution, Long> {

    // Count executions with a particular status for a user's workflows.
    long countByWorkflow_User_IdAndStatus(
            Long userId,
            ExecutionStatus status
    );

    // Retrieve recent executions belonging to a particular user.
    List<Execution> findByWorkflow_User_IdOrderByCreatedAtDesc(
            Long userId
    );

    // Retrieve execution history for one workflow.
    List<Execution> findByWorkflow_IdOrderByCreatedAtDesc(
            Long workflowId
    );

    // Count all executions belonging to a user's workflows.
    long countByWorkflow_User_Id(Long userId);


}