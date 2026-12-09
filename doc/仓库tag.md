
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
