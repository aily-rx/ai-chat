# 阶段三汇报单（W5–W6）

| 项目 | 内容 |
|---|---|
| 实习生 | 林俊宇 |
| 汇报周期 | 第 5–6 周（2026-11-30 至 2026-12-11） |
| 汇报日期 | 2026-12-11 14:00 |
| 指导教师 | （待填写） |
| 仓库 | https://github.com/aily-rx/ai-chat |
| 演示地址 | 前端 http://localhost:5173；后端 http://localhost:8080；Dify http://localhost |
| 版本 tag | `stage3-v1.0`（annotated tag，包含 W6 登录 / 持久化 / 历史 / 异常证据与阶段三材料；推送状态以 `doc/仓库tag.md` 和远程核对结果为准） |
| PR/评审 | W6 在 `feat/w6-auth-persistence` 分支按功能纵向提交后合并 `main`；未创建 GitHub PR；本周同伴交叉 Review 未完成，如实列为遗留 |

## 一、本次硬性检查项自测（只填 1 项）

**检查项：** 现场验证私有化接通：删除外部模型 API Key 后，走通“登录 → 创建任务 → Agent 编排（私有 Dify Workflow，含 ≥1 个工具、1 个分支、1 个人工确认）→ 结果落库 → 历史可查”；现场打开 Dify 模型设置展示 vLLM 已接入且流式输出正常；并制造 1 次接口异常，前端有明确提示、后端有 traceId 日志。

**自测结果：** ☐ Pass　☑ Fail

**原因（不回避）：** 本机无可用 NVIDIA GPU，未部署 vLLM；应用 `.env` 仍使用外部大模型 API，未做“删除外部 API Key 后复跑”。因此不能把私有化项判为 Pass。按用户要求，今日先完成其他可完成部分，第三方模型 / 他人笔记本本地模型接入后移，尚未验证。

**已完成、现场可验证的非模型链路（12/09 实测）：**

- 登录与鉴权：正确账号 `HTTP 200 / code=0`；错误密码 `HTTP 401 / code=4001`；未带令牌 `HTTP 401 / code=4002`。
- 全链路：登录 → `POST /api/workflow/run/stream` → Dify Workflow（21 个 SSE 事件，其中 node=19、message=1、done=1）→ `WAITING_CONFIRM` → 人工确认 `approve` → `SUCCEEDED`；runId `14c0c9d9-1e6c-43e5-a6b9-f9ad6ce469a8`，traceId `a3534caa`。
- 落库与历史：`ai_chat.workflow_task` 中 `id=1`、`user_id=1`、`status=SUCCEEDED`，`result_json` 长度 7141、`JSON_VALID=1`；`GET /api/tasks` 返回 `total=1`，`GET /api/tasks/{runId}` 可读详情。
- 异常定位：错误工作流密钥实例触发上游 401，前端 SSE 返回 `code=5004`、`message=工作流服务暂不可用，请稍后重试`、`traceId=eecf3ea2`；后端日志按同一 traceId 检索到 `upstreamStatus=401`。
- 前端：登录页、登录闸门、请求头注入、历史列表 / 详情；headless Chrome 已验证登录、历史列表和详情；截图见 `doc/evidence-w6/history-detail.png`。
- 自动化：后端 104/104 测试通过；前端生产构建通过。

证据详见 `doc/evidence-w6/2026-12-09-auth-persistence.md`。现场仍以真实操作为准；异常场景的前端截图需在周四走台补齐，未补齐前只展示 SSE + 后端日志证据，不把代码路径写成已截图。

## 二、本周期完成内容（对应计划周次）

1. **W5 登录鉴权**：新增 `users` 用户模型、BCrypt 口令校验、JWT 签发与解析（启动时校验密钥 ≥32 字节）、`HandlerInterceptor` 统一保护 `/api/**`；登录失败与未授权分别返回 `4001` / `4002`。
2. **W5 MySQL 持久化**：新增 `users`、`workflow_task` 表与应用账号；MyBatis-Plus 实体 / Mapper / Service；Workflow 运行创建、确认、重试、失败、过期均同步落库；`run_id` 唯一键 + 写入幂等处理；建表脚本 `scripts/db/w6_schema.sql`。
3. **W5 历史查询**：`GET /api/tasks` 分页列表与 `GET /api/tasks/{runId}` 详情，按用户隔离，查不到返回 `5007`；历史详情读取 `result_json` 还原草稿、节点、工具结果与确认记录；数据库与接口查询已验证，重启后的历史复验安排在 12/10，未验证前不写成已通过。
4. **W6 前端工程化**：登录页与登录闸门、localStorage 会话、统一注入 `Authorization` 请求头、401 自动回到登录页、历史列表 / 分页 / 详情弹层、Workflow 异常提示展示 traceId。
5. **W6 全链路与异常**：真实 Dify Workflow 跑通 19 个 node 事件、人工确认与落库；错误工作流 Key 制造上游 401，SSE `5004` + 日志 traceId 可定位；README、接口文档、环境变量样例、W6 证据同步更新。
6. **未完成边界**：vLLM / 私有 Embedding / Rerank、LangGraph 未开始；应用仍依赖外部模型 API；同伴交叉 Review、Swagger、模板管理未完成。以上不写成已通过。

## 三、现场演示清单（8 分钟，不播录屏）

> 完整话术、命令与兜底见 `docs/demo-script-stage3.md`。本次硬检为 Fail，现场演示以“已完成链路 + 明确缺口”为口径，不伪造私有化结果。

| 时间 / 步骤 | 现场动作 | 预期结果 | 实际结果（准备 / 实测） |
|---|---|---|---|
| 0:00–0:30 仓库与密钥 | `git status`、`git log`、检查 `.env` 未跟踪 | 无 `.env`、无真实 Key、tag 可核对 | 已检查：`.env` 未跟踪；跟踪文件与历史未发现真实 Key |
| 0:30–1:20 登录鉴权 | 未登录访问页面与 `/api/tasks`；用 admin 登录 | 页面跳登录；接口 401；登录成功显示管理员 | 12/09 实测 401/4002、登录 200/0；headless UI 通过；登录口令不写入文档 |
| 1:20–4:10 发起 Workflow | 选择与知识库主题一致的任务“起草一份关于2027年元旦放假安排的通知”，空草稿发起 | 节点进度可见；2 工具 / 1 分支 / 人工确认；进入 `WAITING_CONFIRM` | 12/09 同链路实测 19 个 node、`WAITING_CONFIRM` → 确认后 `SUCCEEDED`；新任务待 12/10 走台复验引用质量 |
| 4:10–5:10 落库与历史 | 切到“历史记录”，打开新记录详情；说明演示前已重启过后端 | 新记录可查；详情含草稿、确认、工具、节点、traceId；重启后旧记录仍在 | 12/09 实测 `workflow_task id=1`、`result_json JSON_VALID=1`；历史列表 / 详情已通过 headless Chrome；重启验证安排在 12/10 |
| 5:10–6:20 异常与 traceId | 用错误工作流 Key 的 8081 实例触发 SSE 错误，grep 同一 traceId 日志 | 前端 / SSE 明确提示；后端日志可定位；不泄露上游堆栈 | 12/09 实测 `code=5004`、traceId `eecf3ea2`、`upstreamStatus=401`；前端提示代码已完成，截图待走台补齐 |
| 6:20–7:10 私有化缺口 | 打开 README / 本汇报单“未完成边界” | 明确说明 vLLM 未接入、外部 Key 未删除、本项 Fail | 如实说明：本机无 GPU；替代方案未验证；不展示伪造的私有模型页 |
| 7:10–8:00 收尾与测试 | 展示 104/104 测试与前端构建记录，说明下周补考计划 | 数据与证据可核对；时间可控 | 12/09 实测 104/104、前端构建通过；周四周五各走台 1–2 遍 |

## 四、问题与解决

| 问题 | 原因 | 措施 / 遗留 |
|---|---|---|
| 私有化项无法完成 | 本机无 NVIDIA GPU，无法部署 vLLM / 私有 Embedding / Rerank；按沟通改为第三方模型或他人笔记本本地模型，今日未验证 | 本项如实 Fail；下周按导师确认的替代口径接入并补“删除外部 Key”复跑证据；Embedding 是否仍外部依赖单独说明 |
| 演示任务与知识库主题不匹配 | 12/09 测试任务“冬季消防安全检查”检出了无关体育赛事文档，格式校验工具走兜底 | 周五改用“2027年元旦放假安排”等与资料主题一致的任务；12/10 走台验证引用质量，异常引用如实说明 |
| 新增鉴权 / 数据库会拖垮原 104 测试 | 原测试没有 JWT，也不应依赖本机 MySQL | 测试配置 `app.auth.enabled=false`；`AuthWebConfig` 与持久化实现使用 `@ConditionalOnProperty` 切换；104/104 保持通过 |
| 异常链路的 traceId 容易丢失 | SSE error、确认、下载、轮询各自 catch，前端原先只显示 message | `useWorkflow` 统一记录 `errorTraceId`，所有失败分支回填；Workflow 错误提示展示 traceId；前端截图待补 |
| 历史可查不代表可继续操作 | 运行态仍在后端内存，重启后 `GET /api/workflow/{runId}` / 确认 / 导出不可用 | 历史结果已落 MySQL，可查详情；继续确认/导出依赖内存状态的限制写入 README，下周评估 `form_token` 持久化 |

## 五、下周期计划（不超过 3 项，可验收）

1. **私有化模型接入（补考第一优先级）**：按导师确认的替代方案接入 OpenAI 兼容模型（第三方 API 或他人笔记本本地模型），在 Dify 建供应商并切换 Workflow；删除外部 LLM Key 后复跑“登录 → 任务 → 人工确认 → 落库 → 历史”，保留供应商配置、流式、删除 Key 前后对比证据；明确 Embedding / Rerank 是否仍依赖外部。
2. **W7 综合项目启动**：产出 PRD-lite、架构图、ER 图、接口清单；以现有登录、Workflow、历史能力为骨架，确定综合项目核心场景与验收口径。
3. **工程补强**：完成 1 次同伴交叉 PR Review（≥3 条意见）；补齐异常 UI 截图、重启后历史验证与部署说明；Swagger / 模板管理仅在主线稳定后做。

## 六、学习笔记（1 个概念 + 1 个踩坑 + 1 个待验证问题）

- **概念：无状态 JWT 鉴权与请求级身份传递。** 登录校验通过后签发带 `uid` / `role` 的 JWT，前端在 `Authorization: Bearer` 中携带；后端拦截器验签后把用户身份放进 request attribute，业务层不依赖 Session。优点是服务端无会话、重启不失效；代价是令牌无法主动吊销、必须控制 TTL，且 localStorage 存储要接受 XSS 风险。
- **踩坑：把生产鉴权 / 数据库依赖直接带进单元测试。** 加鉴权后原 104 个测试没有令牌，接 MySQL 后又要求本机数据库；解决是测试配置关闭 `app.auth.enabled`，并用 `@ConditionalOnProperty` 提供无数据库的 `NoopWorkflowTaskService`，让测试保持可重复。教训：基础设施接入要同时设计“测试替身”和“生产开关”。
- **待验证问题：私有化的验收边界。** 只把 LLM 切到本地 / 第三方，而 Embedding 仍走外部 API，是否算“全链路私有化”？下周接入时要分别验证删除 LLM Key 和删除 Embedding Key 的行为，并把结论写进汇报，不用“能回答”代替“全私有”。

## 七、导师意见

☐ 通过　☐ 补考（1 周内）　☐ 需调整计划

导师签字：____________________　日期：____________________
