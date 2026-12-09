package com.ailyrx.aichat.task;

import java.time.LocalDateTime;

public record WorkflowTaskSummary(
        String runId,
        String title,
        String status,
        String traceId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
