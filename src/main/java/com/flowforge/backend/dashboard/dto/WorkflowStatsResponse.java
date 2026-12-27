package com.flowforge.backend.dashboard.dto;

// Contains aggregate workflow statistics for the dashboard.
public record WorkflowStatsResponse(

        long total,

        long draft,

        long active,

        long archived

) {}