package com.flowforge.backend.execution.entity;

// Represents the lifecycle of one workflow execution.
public enum ExecutionStatus {

    QUEUED,       // Waiting to be picked up.
    RUNNING,      // Currently executing.
    COMPLETED,    // All tasks completed successfully.
    FAILED,       // Execution failed.
    CANCELLED     // Execution was cancelled.
}