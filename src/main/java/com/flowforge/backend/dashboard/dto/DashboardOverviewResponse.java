package com.flowforge.backend.dashboard.dto;

import java.util.List;

// Complete data required by the dashboard overview page.
public record DashboardOverviewResponse(

        WorkflowStatsResponse workflowStats,

        ExecutionStatsResponse executionStats,

        List<RecentWorkflowResponse> recentWorkflows

) {}