package com.ailyrx.aichat.task;

import com.ailyrx.aichat.auth.JwtAuthInterceptor;
import com.ailyrx.aichat.common.ApiResponse;
import com.ailyrx.aichat.config.TraceIdFilter;
import com.ailyrx.aichat.workflow.WorkflowRunException;
import com.ailyrx.aichat.workflow.WorkflowRunView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final WorkflowTaskPort taskPort;

    public TaskController(WorkflowTaskPort taskPort) {
        this.taskPort = taskPort;
    }

    @GetMapping
    public ApiResponse<WorkflowTaskPage> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestAttribute(value = JwtAuthInterceptor.ATTR_USER_ID, required = false) Long userId,
            @RequestAttribute(TraceIdFilter.TRACE_ID_ATTRIBUTE) String traceId) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ApiResponse.ok(taskPort.list(userId, safePage, safeSize), traceId);
    }

    @GetMapping("/{runId}")
    public ApiResponse<WorkflowRunView> detail(
            @PathVariable String runId,
            @RequestAttribute(value = JwtAuthInterceptor.ATTR_USER_ID, required = false) Long userId,
            @RequestAttribute(TraceIdFilter.TRACE_ID_ATTRIBUTE) String traceId) {
        return ApiResponse.ok(
                taskPort.detail(runId, userId).orElseThrow(WorkflowRunException::taskNotFound),
                traceId);
    }
}
