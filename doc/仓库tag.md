# 仓库 Tag 与交付材料索引

## 一、交付版本

| 项目 | 内容 |
|---|---|
| 版本 tag | `stage3-v1.0`（annotated tag；W5–W6 登录 / 持久化 / 历史 / 异常增量与阶段三材料） |
| Tag 指向 | 阶段三材料提交；创建后可用 `git rev-parse stage3-v1.0` 核对 |
| 远程分支 | 2026-12-09 本机无法连接 GitHub（代理 `127.0.0.1:7890` 未启动，直连被重置），`main` 与 `stage3-v1.0` 暂未推送；恢复网络后执行 `git push origin main stage3-v1.0` 并用下方命令核对。未创建 GitHub Release |
| 材料关系 | tag 包含 `docs/` 原始材料与 `doc/` 提交副本；本目录是面向提交的副本汇总，不移动 tag |
| 上一版本 | `stage2-v1.0`（annotated tag，已推送 `origin`，指向阶段二实现提交 `d161bd8`） |

远程核对命令：

```bash
git ls-remote origin refs/heads/main refs/tags/stage3-v1.0 'refs/tags/stage3-v1.0^{}'
```

## 二、阶段三材料清单（W5–W6）

| 文件 | 内容 |
|---|---|
| [`report-stage3.md`](report-stage3.md) | 阶段三一页汇报单：硬检如实标 Fail（私有化未完成）、已完成链路证据、演示清单、问题与下周期计划 |
| [`汇报表-阶段三.xlsx`](汇报表-阶段三.xlsx) | 按 `汇报表.xlsx` 模板填写的双周汇报表；含硬检自测、演示清单、问题、下周期计划和学习笔记 |
| [`demo-script-stage3.md`](demo-script-stage3.md) | 8 分钟现场演示脚本：登录 → Workflow / 人工确认 → 历史 / 落库 → 异常 traceId → 私有化缺口，含预检与兜底 |
| [`learning-notes-stage3.md`](learning-notes-stage3.md) | W5–W6 学习笔记：JWT 拦截器与请求级身份、测试替身踩坑、私有化验收边界 |

原始材料位于 `docs/`：`report-stage3.md`、`demo-script-stage3.md`、`learning-notes-stage3.md`；W6 验证证据位于 `doc/evidence-w6/`。

## 三、阶段二材料（历史）

| 文件 | 内容 |
|---|---|
| [`report-stage2.md`](report-stage2.md) | 阶段二一页汇报单：RAG 硬指标、完成内容、8 分钟演示清单、问题与下周期计划 |
| [`汇报表-阶段二.xlsx`](汇报表-阶段二.xlsx) | 按 `汇报表.xlsx` 模板填写的双周汇报表 |
| [`demo-script-stage2.md`](demo-script-stage2.md) | 8 分钟现场演示脚本：上传 → 引用问答 → 拒答 → Workflow → 校验 → 人工确认 → 导出 |
| [`learning-notes-stage2.md`](learning-notes-stage2.md) | W3–W4 学习笔记：人工确认状态机、驳回重生成踩坑、检索阈值待验证问题 |
