package com.ailyrx.aichat.task;

import com.ailyrx.aichat.workflow.WorkflowRunState;
import com.ailyrx.aichat.workflow.WorkflowRunView;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.auth.enabled", havingValue = "true", matchIfMissing = true)
public class WorkflowTaskService implements WorkflowTaskPort {

    private static final Logger log = LoggerFactory.getLogger(WorkflowTaskService.class);
    private static final int TITLE_MAX = 200;
    private static final int TASK_MAX = 4000;

    private final WorkflowTaskMapper mapper;
    private final ObjectMapper objectMapper;

    public WorkflowTaskService(WorkflowTaskMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public void saveNew(WorkflowRunState state) {
        try {
            mapper.insert(toEntity(state));
        } catch (DuplicateKeyException exception) {
            update(state);
        }
    }

    @Override
    public void update(WorkflowRunState state) {
        String resultJson = toJson(state.toView());
        String citationsJson = toJson(state.getCitations());
        int rows = mapper.update(null, new LambdaUpdateWrapper<WorkflowTask>()
                .eq(WorkflowTask::getRunId, state.getRunId())
                .set(WorkflowTask::getStatus, state.getStatus().name())
                .set(WorkflowTask::getTitle, titleOf(state))
                .set(WorkflowTask::getTaskContent, taskContentOf(state))
                .set(WorkflowTask::getResultJson, resultJson)
                .set(WorkflowTask::getCitationsJson, citationsJson)
                .set(WorkflowTask::getTraceId, state.getTraceId()));
        if (rows == 0) {
            saveNew(state);
        }
    }

    @Override
    public WorkflowTaskPage list(Long userId, int page, int size) {
        if (userId == null) {
            return new WorkflowTaskPage(List.of(), 0, 0, page, size);
        }
        Page<WorkflowTask> result = mapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<WorkflowTask>()
                        .eq(WorkflowTask::getUserId, userId)
                        .orderByDesc(WorkflowTask::getCreatedAt)
                        .orderByDesc(WorkflowTask::getId));
        List<WorkflowTaskSummary> items = result.getRecords().stream()
                .map(task -> new WorkflowTaskSummary(
                        task.getRunId(),
                        task.getTitle(),
                        task.getStatus(),
                        task.getTraceId(),
                        task.getCreatedAt(),
                        task.getUpdatedAt()))
                .toList();
        return new WorkflowTaskPage(items, result.getTotal(), result.getPages(), page, size);
    }

    @Override
    public Optional<WorkflowRunView> detail(String runId, Long userId) {
        if (runId == null || runId.isBlank() || userId == null) {
            return Optional.empty();
        }
        WorkflowTask task = mapper.selectOne(new LambdaQueryWrapper<WorkflowTask>()
                .eq(WorkflowTask::getRunId, runId)
                .eq(WorkflowTask::getUserId, userId));
        if (task == null || task.getResultJson() == null || task.getResultJson().isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(task.getResultJson(), WorkflowRunView.class));
        } catch (JsonProcessingException exception) {
            log.error("workflow task detail parse failed runId={}", runId, exception);
            return Optional.empty();
        }
    }

    private WorkflowTask toEntity(WorkflowRunState state) {
        WorkflowTask entity = new WorkflowTask();
        entity.setRunId(state.getRunId());
        entity.setUserId(state.getOwnerId());
        entity.setTitle(titleOf(state));
        entity.setTaskContent(taskContentOf(state));
        entity.setStatus(state.getStatus().name());
        entity.setResultJson(toJson(state.toView()));
        entity.setCitationsJson(toJson(state.getCitations()));
        entity.setTraceId(state.getTraceId());
        return entity;
    }

    private String titleOf(WorkflowRunState state) {
        String title = state.getDocument() == null ? null : state.getDocument().title();
        if (title == null || title.isBlank()) {
            return "未命名任务";
        }
        return truncate(title, TITLE_MAX);
    }

    private String taskContentOf(WorkflowRunState state) {
        String content = state.getInputs().get("task");
        if (content == null || content.isBlank()) {
            content = titleOf(state);
        }
        return truncate(content, TASK_MAX);
    }

    private String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("工作流记录序列化失败", exception);
        }
    }
}
