package com.ailyrx.aichat.task;

import com.ailyrx.aichat.workflow.WorkflowRunState;
import com.ailyrx.aichat.workflow.WorkflowRunView;
import java.util.Optional;

/**
 * 工作流运行记录持久化端口，测试环境由空实现替代，避免依赖数据库。
 */
public interface WorkflowTaskPort {

    void saveNew(WorkflowRunState state);

    void update(WorkflowRunState state);

    WorkflowTaskPage list(Long userId, int page, int size);

    Optional<WorkflowRunView> detail(String runId, Long userId);
}
