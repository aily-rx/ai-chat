# W6 验证记录：登录鉴权 + 运行持久化 + 历史查询

- 日期：2026-12-09
- 环境：Windows / Java 17 / Spring Boot 3.3.5 / MySQL 8.0.39 / 本地 Dify 1.19.0
- 账号：`admin`（密码不记录在仓库）
- 说明：本文件不含任何 API Key、JWT 或数据库口令。

## 1. 登录与鉴权

| 场景 | 请求 | 结果 |
| --- | --- | --- |
| 正确账号登录 | `POST /api/auth/login` | HTTP 200，`code=0`，role=`ADMIN` |
| 错误密码 | `POST /api/auth/login` | HTTP 401，`code=4001`，`用户名或密码错误` |
| 未带令牌访问业务接口 | `GET /api/tasks` | HTTP 401，`code=4002` |
| 登录后访问历史接口 | `GET /api/tasks?page=1&size=10` | HTTP 200，`code=0` |

JWT 有效期 480 分钟；前端登录后统一在请求头附加 `Authorization: Bearer <token>`。

## 2. 全链路：登录 → Dify 工作流 → 落库 → 历史查询 → 人工确认

- 运行接口：`POST /api/workflow/run/stream`
- Dify runId：`14c0c9d9-1e6c-43e5-a6b9-f9ad6ce469a8`
- 工作流 traceId：`a3534caa`
- SSE 事件：21 个，其中 node=19、message=1、done=1
- 首次状态：`WAITING_CONFIRM`
- 人工确认：`POST /api/workflow/{runId}/confirm`，action=`approve`
- 确认后状态：`SUCCEEDED`
- 历史列表返回：`total=1`，首条 runId 与上述一致
- 历史详情：`GET /api/tasks/{runId}` 返回 `status=WAITING_CONFIRM`、nodes=10、traceId=`a3534caa`

## 3. MySQL 落库校验

```text
id=1  user_id=1  status=SUCCEEDED
title 与任务原文一致（中文校验通过）
result_json 长度=7141，JSON_VALID=1
```

对应表：`ai_chat.workflow_task`，唯一键 `run_id`，外键 `user_id -> users.id`。

## 4. 异常演示：上游工作流鉴权失败

构造方式：在同一份代码上以错误的 `DIFY_WORKFLOW_API_KEY` 启动 8081 实例，模拟上游返回 401。

前端 SSE 收到：

```json
{
  "event": "error",
  "code": 5004,
  "message": "工作流服务暂不可用，请稍后重试",
  "traceId": "eecf3ea2"
}
```

后端日志可用同一 traceId 定位：

```text
WARN [eecf3ea2] DifyWorkflowClient : dify workflow http error traceId=eecf3ea2 upstreamStatus=401
WARN [eecf3ea2] WorkflowService     : workflow failed traceId=eecf3ea2 upstreamStatus=401 message=工作流服务暂不可用，请稍后重试
```

前端 `WorkflowView` 已在错误提示下方展示 `traceId`；异常场景的浏览器截图待周五演示时补充（见第 7 节）。

## 5. 浏览器 UI 冒烟（headless Chrome）

- 登录页渲染：AI 公文助手、用户名/密码输入框、登录按钮均存在
- 使用 `admin` 登录后进入主界面，顶部显示“管理员 / 退出”
- 历史记录页：列表加载成功，显示“冬季消防安全检查”任务与“已通过”状态
- 点击“查看详情”：详情弹层显示草稿、人工确认、工具结果、节点和 traceId
- 截图：`doc/evidence-w6/history-detail.png`
- 标记文件：`doc/evidence-w6/ui-smoke.txt`

## 6. 自动化测试

- `mvn test`：104 个测试通过，0 失败
- `npm run build`：Vite 生产构建通过

## 7. 待办与注意

1. 本次演示任务的 RAG 引用了与“消防检查”不匹配的体育赛事文件，导致格式校验工具走兜底。周五演示时应选择与知识库文档主题一致的任务，避免引用质量干扰验收。
2. 异常演示的前端截图待周五正式演示时补充；当前已通过无头浏览器验证登录和历史页面，异常提示的 traceId 展示代码路径已完成。
3. 私有化模型切换（第三方/他人笔记本）按计划放在本周后半段或下周，不在今天验证。
