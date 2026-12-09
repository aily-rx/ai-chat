package com.ailyrx.aichat.task;

import java.util.List;

public record WorkflowTaskPage(
        List<WorkflowTaskSummary> items,
        long total,
        long pages,
        int page,
        int size) {
}
