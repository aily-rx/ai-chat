# 阶段三学习笔记（W5–W6）

| 项目 | 内容 |
|---|---|
| 实习生 | 林俊宇 |
| 汇报周期 | 第 5–6 周（2026-11-30 至 2026-12-11） |
| 交付版本 | `stage3-v1.0`（W6 登录 / 持久化 / 历史增量的 annotated tag） |
| 记录日期 | 2026-12-09 |

## 一、概念：无状态 JWT 鉴权与请求级身份传递

**JWT 不是“加密 Token”，而是“可验签的声明”。** 登录成功后，后端用服务端密钥对 `sub`（用户名）、`uid`（用户 ID）、`role`（角色）、签发时间与过期时间做 HMAC-SHA256 签名；前端只保存 Token，不保存口令。后续请求携带：

```http
Authorization: Bearer <token>
```

后端的 `JwtAuthInterceptor` 在 `preHandle` 中完成四件事：

1. `OPTIONS` 预检直接放行，避免 CORS 预检被 401；
2. 检查 `Bearer ` 前缀，缺失时返回 `401 + code=4002`；
3. 验签并解析 `uid` / `role`，把身份写入 request attribute（`authUserId` 等）；
4. Controller 通过 `@RequestAttribute` 读取身份，业务层不需要接触 Token 或 Session。

项目中的几个关键取舍：

- **与 Session 的区别**：服务端不保存登录态，重启后 Token 仍有效；代价是**无法主动吊销**，只能靠短 TTL（本项目 480 分钟）和改密钥使全部 Token 失效。生产化需要 refresh token、黑名单或短期 Token + 轮换密钥。
- **错误码要分层**：账号或密码错误是 `4001`（凭证问题），缺少 / 过期 / 伪造 Token 是 `4002`（未授权）。前端只在 401 时清理会话并回登录页，登录接口的 401 由登录页自己展示，避免“输错密码就被登出”的混乱。
- **入口要显式白名单**：拦截 `/api/**`，排除 `/api/auth/**` 与 `/api/health`；新增公开接口时必须显式加排除，否则默认受保护。这是“默认拒绝”的思路。
- **前端存储是安全边界**：Token 放 localStorage 便于刷新后保持登录，但一旦 XSS 就能被读取；更严格的方案是 HttpOnly Cookie + CSRF 防护。本项目是本地演示，接受该风险并在 README 写明。
- **密钥启动即校验**：`JwtService` 构造时要求 `JWT_SECRET` 至少 32 字节，弱密钥直接启动失败，避免“能跑但不安全”的默认配置。

## 二、踩坑：生产鉴权 / 数据库依赖把原测试拖下水

**现象**：W6 加入 JWT 拦截器后，原有 104 个接口测试没有令牌，预期会全部 401；再加入 MySQL 持久化后，测试还需要本机数据库，CI 或换机就不可重复。

**原因**：鉴权是横切关注点，拦截器注册后默认作用于 `/api/**`；持久化实现如果无条件注入 `WorkflowTaskMapper`，测试上下文就必须提供 DataSource。功能代码“在真实环境能跑”不等于“测试环境可构建”。

**解决**：

1. 测试配置 `backend/src/test/resources/application.properties` 设置 `app.auth.enabled=false`；
2. `AuthWebConfig` 使用 `@ConditionalOnProperty(name = "app.auth.enabled", havingValue = "true", matchIfMissing = true)`，测试时不注册拦截器；
3. `WorkflowTaskService` 生产实现用同名条件启用，另提供 `NoopWorkflowTaskService`（`havingValue = "false"`）返回空列表 / 空详情，保证测试不碰 MySQL；
4. Controller 的 `@RequestAttribute` 设为 `required = false`，鉴权关闭时用户 ID 为 `null`，列表返回空页、详情返回 `5007`，不抛 500；
5. 最终 `mvn test` 仍为 104/104 通过，真实环境用 `.env` 打开鉴权并连接 MySQL。

**复用教训**：基础设施接入要同时设计“生产实现 + 测试替身 + 开关”，否则新功能会把原有测试全部变成集成测试。

**做得不够好的地方**：当前用 `app.auth.enabled` 同时控制鉴权与持久化，语义耦合——测试关闭鉴权时顺带关闭了落库，不能单独测试“鉴权开 + 持久化关”。更干净的做法是拆成 `app.auth.enabled` 与 `app.persistence.enabled`（或使用 Spring profile），这是下周可执行的改进。

## 三、待验证问题：私有化的验收边界

**问题**：第 3 次硬检要求“删除外部模型 API Key 后走通全链路”，并展示 Dify 模型列表来自私有 vLLM。本机没有可用 NVIDIA GPU，无法部署 vLLM；按沟通改为第三方模型或他人笔记本本地模型，但今天没有验证。更关键的是：即使把 LLM 换成第三方 / 本地模型，**RAG 的 Embedding 仍可能走外部 API**，删除 Embedding Key 后检索会断。那“能回答”是否等于“私有化完成”？

**待验证的三条边界**：

1. **LLM Key 边界**：删除 `LLM_API_KEY` 后，Chat / Workflow 是否还能流式输出；如果 Dify 的供应商配置仍指向外部，必须如实标注。
2. **Embedding Key 边界**：知识库检索依赖 Embedding；更换或删除 Embedding 供应商后，已入库向量是否兼容、检索是否仍命中，需要单独复测，不能只看生成是否成功。
3. **替代方案口径**：第三方 API、他人笔记本上的 OpenAI 兼容服务、本机 vLLM 三者的“私有化”程度不同；需要导师确认哪种算数、证据要求是什么（供应商页、`/v1/models`、流式、删除 Key 前后对比）。

**下周实验设计**：固定一条“登录 → 任务 → 人工确认 → 落库 → 历史”主链；分别记录删除 LLM Key、删除 Embedding Key 两次结果；保留 Dify 供应商配置截图、SSE 流式片段、失败时的 traceId；任何一项不通过都写 Fail，不用“Workflow 能跑”代替“全私有”。

## 四、补充：W6 证据口径

- **落库证据**：`workflow_task` 的 `run_id` 唯一、`user_id` 外键；12/09 实测 `id=1`、`result_json` 7141 字节、`JSON_VALID=1`，中文标题未乱码。
- **历史证据**：`GET /api/tasks` 按 `user_id` 过滤并按时间倒序；详情从 `result_json` 还原视图，重启后端仍可查；但运行态仍在内存，重启后不能继续确认 / 导出。
- **异常证据**：错误工作流 Key 触发上游 401，SSE 返回 `code=5004` + `traceId=eecf3ea2`；用同一 traceId 在日志中检索到 `upstreamStatus=401`，证明“前端提示 + 后端定位”闭环。
- **UI 证据**：headless Chrome 已实测登录页、历史列表与详情；异常场景的浏览器截图尚未补齐，汇报前不把代码路径写成已截图。
- **边界证据**：应用仍使用外部模型 API；vLLM / 私有 Embedding / Rerank / LangGraph 未开始；本项硬检 Fail，不用“部分完成”包装成 Pass。
