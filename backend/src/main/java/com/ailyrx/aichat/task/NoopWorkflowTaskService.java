package com.ailyrx.aichat.task;

import com.ailyrx.aichat.workflow.WorkflowRunState;
import com.ailyrx.aichat.workflow.WorkflowRunView;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * 关闭鉴权时（测试环境）不落库，保证既有接口测试不依赖数据库。
 */
@Service
@ConditionalOnProperty(name = "app.auth.enabled", havingValue = "false")
public class NoopWorkflowTaskService implements WorkflowTaskPort {

    @Override
    public void saveNew(WorkflowRunState state) {
    }

    @Override
    public void update(WorkflowRunState state) {
    }

    @Override
    public WorkflowTaskPage list(Long userId, int page, int size) {
        return new WorkflowTaskPage(List.of(), 0, 0, page, size);
    }

    @Override
    public Optional<WorkflowRunView> detail(String runId, Long userId) {
        return Optional.empty();
    }
}
