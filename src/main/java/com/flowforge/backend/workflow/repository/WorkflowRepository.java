package com.flowforge.backend.workflow.repository;

import com.flowforge.backend.execution.entity.ExecutionStatus;
import com.flowforge.backend.workflow.entity.Workflow;
import com.flowforge.backend.workflow.entity.WorkflowStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowRepository
        extends JpaRepository<Workflow, Long> {

    // Find all workflows belonging to a particular user.
    List<Workflow> findByUser_Id(Long userId);

    // Find workflows ordered by their most recent modification.
    List<Workflow> findByUser_IdOrderByUpdatedAtDesc(Long userId);

    // Count workflows belonging to a user with a particular status.
    long countByUser_IdAndStatus(Long userId, WorkflowStatus status);

    // Find a workflow only if it belongs to the specified user.
    Optional<Workflow> findByIdAndUser_Id(Long id, Long userId);

    long countByUser_Id(Long userId);

    Page<Workflow> findByUser_IdOrderByUpdatedAtDesc(
            Long userId,
            Pageable pageble//allow only the data we need
    );


}
