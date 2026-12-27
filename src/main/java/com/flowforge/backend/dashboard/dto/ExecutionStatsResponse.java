package com.flowforge.backend.dashboard.dto;

// Contains aggregate execution statistics.
public record ExecutionStatsResponse(

        long total,

        long queued,

        long running,

        long completed,

        long failed,

        long cancelled

) {}