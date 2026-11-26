# 阶段二今日交付材料

> 打包日期：2026-11-26
> 用途：今日材料提交与 2026-11-27 14:00 汇报
> 说明：本目录是提交版材料汇总；工程实现、完整验证证据与评审记录仍以仓库 `docs/` 为准。

## 一、交付版本

| 项目 | 内容 |
|---|---|
| 版本 tag | `stage2-v1.0`（annotated tag，已推送 `origin`） |
| Tag 指向 | 阶段二实现提交 `d161bd8` |
| 远程分支 | `main` 已推送 `origin` |
| GitHub Release | 未创建，需另行明确授权 |
| 材料关系 | tag 已包含原始 W4 材料（`docs/`）；本目录是面向提交的副本汇总，不移动 tag |

远程核对命令：

```bash
git ls-remote origin refs/heads/main refs/tags/stage2-v1.0 'refs/tags/stage2-v1.0^{}'
```

## 二、材料清单

| 文件 | 内容 |
|---|---|
| [`report-stage2.md`](report-stage2.md) | 阶段二一页汇报单：硬指标、完成内容、8 分钟演示清单、问题与下周期计划 |
| [`汇报表-阶段二.xlsx`](汇报表-阶段二.xlsx) | 按 `汇报表.xlsx` 模板填写的双周汇报表；含硬指标、演示清单、问题、下周期计划和学习笔记 |
| [`demo-script-stage2.md`](demo-script-stage2.md) | 8 分钟现场演示脚本：上传 → 引用问答 → 拒答 → Workflow → 校验 → 人工确认 → 导出，含兜底话术 |
| [`learning-notes-stage2.md`](learning-notes-stage2.md) | W3–W4 学习笔记：人工确认状态机、驳回重生成踩坑、检索阈值待验证问题 |

## 三、已通过的关键指标

- 15 题评测：A/B 均命中 10/10、拒答 5/5、非拒答引用完整 10/10。
- 后端全量测试：104/104；前端构建：38 modules。
- Workflow E2E：17/17 步；文档/DSL 一致性：8/8（仅保留既有 `DIFY_SEPARATOR` warning）。
- 证据与未完成边界见[阶段二已知边界与后续处理](../docs/stage2-known-boundaries.md)、[技术验证记录](../docs/stage2-tech-validation.md)。

## 四、提交前提醒

- 本目录不包含 `.env`、真实 API Key、真实资料或评测导出。
- 现场演示前仍需按脚本完成一次 8 分钟人工走台，并复验临时上传库与单列拒答。
- GitHub Release、tag 无覆盖复跑、PR/同伴评审尚未完成，不得写成已通过。
