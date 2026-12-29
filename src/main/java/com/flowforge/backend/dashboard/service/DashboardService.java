package com.flowforge.backend.dashboard.service;

import com.flowforge.backend.dashboard.dto.DashboardOverviewResponse;
import com.flowforge.backend.dashboard.dto.WorkflowStatsResponse;
import com.flowforge.backend.dashboard.dto.ExecutionStatsResponse;
import com.flowforge.backend.dashboard.dto.RecentWorkflowResponse;

import com.flowforge.backend.execution.entity.ExecutionStatus;
import com.flowforge.backend.execution.repository.ExecutionRepository;

import com.flowforge.backend.workflow.entity.Workflow;
import com.flowforge.backend.workflow.entity.WorkflowStatus;
import com.flowforge.backend.workflow.repository.WorkflowRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    // Spring automatically injects these repositories.
    private final WorkflowRepository workflowRepository;
    private final ExecutionRepository executionRepository;

    // Read-only transaction because this service only retrieves data.
    @Transactional(readOnly = true)
    public DashboardOverviewResponse getOverview(Long userId) {

        /*
         * STEP 1: Calculate workflow statistics.
         */

        long totalWorkflows =
                workflowRepository.countByUser_Id(userId);

        long draftWorkflows =
                workflowRepository.countByUser_IdAndStatus(
                        userId,
                        WorkflowStatus.DRAFT
                );

        long activeWorkflows =
                workflowRepository.countByUser_IdAndStatus(
                        userId,
                        WorkflowStatus.ACTIVE
                );

        long archivedWorkflows =
                workflowRepository.countByUser_IdAndStatus(
                        userId,
                        WorkflowStatus.ARCHIVED
                );

        // Combine workflow counts into one DTO.
        WorkflowStatsResponse workflowStats =
                new WorkflowStatsResponse(
                        totalWorkflows,
                        draftWorkflows,
                        activeWorkflows,
                        archivedWorkflows
                );

        /*
         * STEP 2: Calculate execution statistics.
         */

        long totalExecutions =
                executionRepository.countByWorkflow_User_Id(userId);

        long queuedExecutions =
                executionRepository.countByWorkflow_User_IdAndStatus(
                        userId,
                        ExecutionStatus.QUEUED
                );

        long runningExecutions =
                executionRepository.countByWorkflow_User_IdAndStatus(
                        userId,
                        ExecutionStatus.RUNNING
                );

        long completedExecutions =
                executionRepository.countByWorkflow_User_IdAndStatus(
                        userId,
                        ExecutionStatus.COMPLETED
                );

        long failedExecutions =
                executionRepository.countByWorkflow_User_IdAndStatus(
                        userId,
                        ExecutionStatus.FAILED
                );

        long cancelledExecutions =
                executionRepository.countByWorkflow_User_IdAndStatus(
                        userId,
                        ExecutionStatus.CANCELLED
                );

        // Combine execution counts into one DTO.
        ExecutionStatsResponse executionStats =
                new ExecutionStatsResponse(
                        totalExecutions,
                        queuedExecutions,
                        runningExecutions,
                        completedExecutions,
                        failedExecutions,
                        cancelledExecutions
                );

        /*
         * STEP 3: Retrieve the five most recently updated workflows.
         */

        List<RecentWorkflowResponse> recentWorkflows =
                workflowRepository
                        .findByUser_IdOrderByUpdatedAtDesc(
                                userId,
                                PageRequest.of(0, 5)
                        )
                        .getContent()
                        .stream()

                        // Convert database entities into safe DTOs.
                        .map(this::convertToRecentWorkflowResponse)

                        .toList();

        /*
         * STEP 4: Combine everything into one dashboard response.
         */

        return new DashboardOverviewResponse(
                workflowStats,
                executionStats,
                recentWorkflows
        );
    }

    // Converts a Workflow entity into the DTO used by the frontend.
    private RecentWorkflowResponse convertToRecentWorkflowResponse(
            Workflow workflow
    ) {

        return new RecentWorkflowResponse(
                workflow.getId(),
                workflow.getName(),
                workflow.getDescription(),
                workflow.getStatus(),
                workflow.getCreatedAt(),
                workflow.getUpdatedAt()
        );
    }
}