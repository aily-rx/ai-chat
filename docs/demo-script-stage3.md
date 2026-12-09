# 阶段三 W6 现场演示脚本（8 分钟）

> 汇报：2026-12-11 14:00，每人 20 分钟 = 现场演示 8 分钟 + 设计讲解 7 分钟 + 导师答辩 5 分钟。
> 第 3 次硬检：删除外部模型 Key 后验证私有化全链路 + Dify vLLM + 异常 traceId。
> **本次自测为 Fail**：本机无 GPU，vLLM / 私有模型未接入，外部 Key 未删除。现场只演示已完成的登录、Workflow、落库、历史与异常链路，并明确说明私有化缺口；不伪造 Dify 私有模型页，不播录屏。
> 材料与证据：`docs/report-stage3.md`、`doc/evidence-w6/2026-12-09-auth-persistence.md`。

## 0. 演示前 15 分钟检查

### 0.1 环境

- [ ] Docker Desktop / Dify 容器运行中（**不执行** `docker compose down -v`）；MySQL80 服务运行中。
- [ ] 后端 8080：`curl -s http://localhost:8080/api/health` 返回 `code=0`。
- [ ] 前端 5173：`npm run dev` 已启动，`VITE_USE_MOCK=false`。
- [ ] **演示前重启一次后端 8080**，再打开历史记录确认 12/09 的记录仍在；这是“结果已落 MySQL、重启后历史可查”的现场证明。
- [ ] 浏览器使用无痕窗口（或清空 localStorage），确保首次进入显示登录页。
- [ ] 准备终端标签 1：仓库检查；标签 2：未登录 401 + 异常 SSE / 日志；标签 3（可选）：8081 错误密钥实例日志。
- [ ] 不打开、不投屏 `.env`；不在终端历史中留下真实 Key。

### 0.2 预置错误密钥实例（异常演示用）

在仓库根目录另开一个终端，用**错误的工作流 Key** 启动 8081，并关闭鉴权以便现场直接 curl（鉴权链路已在 8080 单独演示）：

```bash
mkdir -p logs/regression/20261211-demo
DIFY_WORKFLOW_API_KEY=wrong-demo-key \
AUTH_ENABLED=false \
SERVER_PORT=8081 \
mvn -f backend/pom.xml spring-boot:run > logs/regression/20261211-demo/backend-8081.log 2>&1 &
```

启动后确认 `curl -s http://localhost:8081/api/health` 可用。该实例模拟上游 401，不改动 8080 和 `.env`；演示结束只停止 8081 进程。

> 若显式环境变量未覆盖 `.env` 中的应用 Key，检查启动日志确认 8081 使用的是 `wrong-demo-key`；不要为了演示去修改 `.env` 中的真实 Key。

### 0.3 演示任务

- 主任务：`起草一份关于2027年元旦放假安排的通知`，草稿留空。
- 选择理由：与知识库中的《国务院办公厅关于2027年部分节假日安排的通知》主题一致，避免 12/09“冬季消防安全检查”检索到无关体育赛事文档的问题。
- **必须在 12/10 走台复验**：确认引用指向节假日文档、格式/术语工具结果可解释；若仍出现无关引用，现场如实指出，不隐藏、不临时换题掩盖。

## 1. 8 分钟速查

| 时间 | 现场动作 | 预期 | 超时 / 失败兜底 |
|---|---|---|---|
| 0:00–0:30 | 展示仓库状态、`.env` 未跟踪、tag / 提交 | 无真实 Key；仓库可复现 | 展示 `.gitignore` 与 `git ls-files` |
| 0:30–1:20 | 未登录访问业务接口；页面登录 admin | 401/4002；登录成功显示管理员 | 接口 401 用 curl 证明；登录失败则如实说明并切证据 |
| 1:20–4:10 | 发起“2027年元旦放假安排”Workflow | 节点进度；2 工具 / 1 分支 / 人工确认；`WAITING_CONFIRM` | 生成慢则继续讲节点；超过 90 秒用 E2E 证据并说明现场未完成 |
| 4:10–5:10 | 切历史记录，打开新任务详情；说明演示前重启过后端 | 新记录可查；详情含草稿 / 确认 / 工具 / 节点 / traceId | 用 12/09 记录与 DB 证据兜底，不伪造新任务 |
| 5:10–6:20 | 8081 错误 Key 实例触发 SSE 错误；grep 同 traceId 日志 | `code=5004` + traceId；日志 `upstreamStatus=401` | 用 12/09 已保存的 SSE JSON + 后端日志证据；明确截图待补 |
| 6:20–7:10 | 打开汇报单“未完成边界”，说明私有化 Fail | 明确 vLLM 未接入、外部 Key 未删、下周补考 | 不展示外部模型供应商页冒充 vLLM；不念完成度 |
| 7:10–8:00 | 展示 104/104 与前端构建记录；收尾 | 证据可核对，时间可控 | 时间不足只说结果，细节留答辩 |

## 2. 仓库与密钥（0:00–0:30）

```bash
git status --short
git log --oneline -3
git ls-files | grep -E '(^|/)\.env$' || echo "no .env tracked"
```

话术：真实 LLM / Dify Key 只在本地 `.env`，`.env` 不入库；前端不持有任何 Key。W6 代码在 `feat/w6-auth-persistence` 分支提交后合并 `main`，阶段三 tag 为 `stage3-v1.0`；远程推送状态以 `doc/仓库tag.md` 为准，不伪造 GitHub Release / PR。

## 3. 登录与鉴权（0:30–1:20）

1. 无痕窗口打开 `http://localhost:5173`，预期停在登录页，未渲染工作台。
2. 终端执行未登录请求：

```bash
curl -s -o /dev/null -w '%{http_code}\n' http://localhost:8080/api/tasks
```

预期 `401`；如需展示响应体：

```bash
curl -s http://localhost:8080/api/tasks
```

预期 `code=4002`（未授权），而不是业务错误。说明 `4001` 专指账号或密码错误，`4002` 指令牌缺失 / 无效；前端收到 401 会清理会话并回到登录页。

3. 在页面输入本机 `admin` 口令登录（口令不写入文档、不截图保存）；预期顶部显示“管理员 / 退出”。
4. 若登录失败：先用 12/09 证据说明登录接口已通过，再现场排查；不改代码、不绕过鉴权。

## 4. 发起 Workflow（1:20–4:10）

1. 切到“公文工作流”，任务填写：`起草一份关于2027年元旦放假安排的通知`，草稿留空。
2. 点击发起，指出 SSE 节点进度：意图分支 → 知识检索 → 草稿生成 → 格式检查 → 术语检查 → 汇总 → 人工确认。
3. 等待 `WAITING_CONFIRM`，展示待确认草稿；说明：
   - 2 个 HTTP 工具：格式检查、术语检查；
   - 1 个条件分支：意图 / 已有草稿；
   - 1 个人工确认：`human_input`；
   - 1 个工具失败兜底：失败时保留草稿，不伪造“检查通过”。
4. 说明 `form_token` 只在后端、前端只拿业务 `runId`；运行态在后端内存，历史快照才落 MySQL。
5. 若任务生成慢或引用跑偏：如实说出实际结果，展示节点与工具结果；不把无关引用解释成“命中”。

## 5. 人工确认与落库（如时间允许，4:10 前完成）

1. 在草稿末尾追加可识别文本：`【演示修改】请各部门于本周五前反馈。`
2. 选择“修改后通过”，预期 `SUCCEEDED`；确认历史出现 `WAITING_CONFIRM → SUCCEEDED`。
3. 说明只有 `SUCCEEDED` 允许导出；本环节重点不是导出，而是确认后的状态同步到 MySQL。

## 6. 历史与持久化（4:10–5:10）

1. 点击顶部“历史记录”，预期列表按时间倒序显示；演示前重启过后端，12/09 的历史仍在。
2. 打开 12/09 的记录（或刚创建的新记录）详情，展示草稿、人工确认、工具结果、节点与 traceId。
3. 说明历史详情来自 `workflow_task.result_json`，不是内存；`run_id` 唯一、按 `user_id` 隔离，未登录看不到。
4. 现场可补读只读数据库证据（提前准备好命令，避免投屏口令）：12/09 已验证 `id=1`、`result_json` 7141 字节、`JSON_VALID=1`。现场不为了“好看”手改数据。

> 历史可查不等于可继续操作：重启后 `GET /api/workflow/{runId}`、确认、导出仍依赖内存运行态；这是下周要解决的边界，不把历史详情说成可恢复运行。

## 7. 异常与 traceId（5:10–6:20）

1. 在终端调用 8081 错误密钥实例（无需令牌）：

```bash
curl -sN -X POST http://localhost:8081/api/workflow/run/stream \
  -H 'Content-Type: application/json' \
  -d '{"input":"异常演示","draft":""}'
```

2. 预期 SSE 返回：

```json
{"event":"error","code":5004,"message":"工作流服务暂不可用，请稍后重试","traceId":"<现场生成>"}
```

3. 复制该 traceId，检索 8081 日志：

```bash
grep '<现场traceId>' logs/regression/20261211-demo/backend-8081.log
```

预期包含 `upstreamStatus=401`，证明前端提示与后端日志可关联。说明不会把上游 Key / 堆栈返回前端。
4. 前端提示：`WorkflowView` 已在错误提示下展示 traceId；12/09 尚未补异常场景浏览器截图。若 12/10 走台已补齐，可展示一张标注“走台截图”的证据；**未补齐则只展示 SSE + 日志，并明确说明前端截图缺失**，不拿代码路径冒充已截图。
5. 若 8081 未启动或 curl 失败：直接展示 12/09 保存的 `doc/evidence-w6/exception-sse-error.json` 与 `exception-backend-trace.txt`，说明这是已固化的现场证据。

## 8. 私有化缺口与收尾（6:20–8:00）

1. 打开 `docs/report-stage3.md` 第一节，明确说：**本次硬检 Fail**。本机无 NVIDIA GPU，vLLM / 私有 Embedding / Rerank 未部署；应用 `.env` 仍使用外部模型 API，未做删除外部 Key 复跑；第三方 / 他人笔记本模型方案今天未验证。
2. 不打开 Dify 模型供应商页冒充私有 vLLM；不把“Workflow 能跑”说成“私有化完成”。
3. 下周第一优先级：按导师确认的替代方案接入并保留三类证据——Dify 供应商配置、流式输出、删除外部 Key 前后的链路对比；同时验证 Embedding 是否仍依赖外部。
4. 收尾：展示 104/104 测试与前端构建记录；停止 8081 实例；不执行 `docker compose down -v`，不提交 `.env`、日志、录屏。

## 9. 演示后清理（不计入 8 分钟）

```bash
# 找到并只停止 8081 实例（不要误杀 8080）
netstat -ano | findstr :8081
taskkill /PID <8081_PID> /F
```

- 保留 `logs/regression/20261211-demo/` 供复盘（未跟踪）；如需保留证据，摘录脱敏后放入 `doc/evidence-w6/`。
- 确认 8080、5173、Dify 仍可访问；不要执行 `docker compose down -v`。

## 10. 设计讲解（7 分钟）提纲

1. **学了什么**：无状态 JWT 与拦截器、请求级身份传递；MyBatis-Plus 持久化与幂等写入；SSE 错误的 traceId 贯穿前后端；条件化 Bean 隔离测试依赖。
2. **怎么设计**：Vue3 → Vite 代理 → `JwtAuthInterceptor` → Controller → Service → Dify / MySQL；运行态（内存）与历史快照（MySQL）分开；统一错误码 `4001` / `4002` / `5004` / `5007`；TraceIdFilter 为每个请求生成并回传 traceId。
3. **为什么这样选**：不引入完整 Spring Security / RBAC，按 W6 最小范围用拦截器；MyBatis-Plus 降低 CRUD 成本；`@ConditionalOnProperty` 让 104 个原测试不依赖 MySQL；JSON 快照保留 Workflow 视图的完整结构。
4. **失败案例**：① 私有化未完成——无 GPU，如实 Fail；② 测试任务与知识库主题不匹配，检索到无关体育赛事文档——改选主题一致任务并走台验证；③ 异常 traceId 跨分支丢失——统一 `errorTraceId` 并补日志证据。
5. **边界与下一步**：无刷新令牌 / 主动吊销；localStorage XSS 风险；重启后运行态不可恢复；私有 Embedding 若仍外部，不能称全私有；同伴 Review 补做。

## 11. 答辩准备（5 分钟）

- **概念**：JWT 与 Session 的区别；为什么 `4001` 与 `4002` 要分开；SSE 与普通 HTTP 错误的传播差异。
- **代码**：拦截器如何注入用户身份；`@ConditionalOnProperty` 如何在测试中关闭鉴权 / 持久化；`run_id` 唯一键与重复写入如何处理；为什么历史详情读 `result_json` 而不是内存。
- **业务**：登录 / 历史 / 任务落库对业务的价值；私有化项为什么 Fail、补考怎么证明；删除外部 Key 后 Embedding 检索是否会断；多用户隔离与数据归属。
- **口径**：现场演示不播录屏；未完成项如实写；异常截图缺失就说缺失；不拿外部模型供应商页冒充 vLLM。
