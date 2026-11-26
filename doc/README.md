# 阶段二仓库 Tag 文档：`stage2-v1.0`

> 文档日期：2026-11-26
> 用途：记录阶段二交付 tag 的对象、提交、远程状态、校验方式与已知边界
> 相关记录：[发布 tag 详细记录](../docs/release-tag.md)、[技术验证](../docs/stage2-tech-validation.md)、[已知边界](../docs/stage2-known-boundaries.md)、[PR 与评审记录](../docs/pr-log.md)

## 一、Tag 基本信息

| 项目 | 内容 |
|---|---|
| Tag 名称 | `stage2-v1.0` |
| Tag 类型 | annotated tag |
| 创建时间 | 2026-11-26 16:54:33 +0800 |
| Tagger | AIlrx |
| 本地 tag 对象 | `e0c73e38f142427b1a6cf222e54c3566c709f4c1` |
| 指向 commit | `d161bd8cae0a3a02befa17017842f07423e31814`（`d161bd8`） |
| 提交标题 | `feat(stage2): 完成 W4 收口与 FR-10/FR-13 增量` |
| 远程状态 | 已推送 `origin`；远程 tag 对象与 peeled commit 已核对 |
| GitHub Release | 未创建 |
| main 关系 | tag 固定指向 `d161bd8`；其后 `main` 的文档与交付材料提交不移动 tag |

## 二、Tag 消息

```text
阶段二本地交付 v1.0：RAG 引用、Workflow 人工确认、FR-10 驳回回退与 FR-13 导出引用
```

## 三、Tag 包含的内容

- FR-10 驳回回退：`RETRYING`、`retryCount`、后台重新生成、二次驳回终态；
- FR-13 导出引用：Workflow 视图 `citations`、Markdown/DOCX 引用列表与确认记录；
- Workflow 引用收集：`WorkflowEventCollector` 兼容 `[...]` 与 `{"value":[...]}` 两种输出形状；
- W4/S10 材料：汇报单、学习笔记、8 分钟演示脚本、技术验证、评测报告、PR 记录、发布记录和已知边界；
- 验证结果：后端 104/104、前端 38 modules、Workflow E2E 17/17、W4 15 题指标达标；
- 远程仓库可通过 tag 直接检出阶段二实现与原始 W4 文档。

## 四、Tag 不包含的内容

- `doc/` 目录及其中的提交版材料副本与 Excel 汇报表；
- tag 创建后的文档状态提交和交付材料提交；
- GitHub Release 页面；
- tag 无覆盖干净克隆复跑证据。

`doc/` 是面向提交的汇总副本，代码与验收结论以 tag 指向的 `d161bd8` 为准。若要求 tag 必须包含 `doc/` 目录，需要新建 tag 或取得明确授权后重打 tag；当前不移动已推送的 `stage2-v1.0`。

## 五、远程校验

```bash
git ls-remote origin refs/tags/stage2-v1.0 'refs/tags/stage2-v1.0^{}'
```

预期结果：

```text
e0c73e38f142427b1a6cf222e54c3566c709f4c1    refs/tags/stage2-v1.0
d161bd8cae0a3a02befa17017842f07423e31814    refs/tags/stage2-v1.0^{}
```

本地校验：

```bash
git cat-file -p stage2-v1.0
git show -s --format="%H %s" stage2-v1.0^{}
git describe --tags --exact-match stage2-v1.0^{}
```

不得删除、强推或改写已推送的 `stage2-v1.0`；不得用 `stage1-v1.4` 替代阶段二交付。

## 六、交付材料索引

| 文件 | 内容 |
|---|---|
| [`汇报表-阶段二.xlsx`](汇报表-阶段二.xlsx) | 按模板填写的双周汇报表 |
| [`demo-script-stage2.md`](demo-script-stage2.md) | 8 分钟现场演示脚本 |
| [`learning-notes-stage2.md`](learning-notes-stage2.md) | W3–W4 学习笔记 |
| [`../docs/report-stage2.md`](../docs/report-stage2.md) | 阶段二汇报单正文 |

## 七、已知边界

- GitHub Release 未创建，需另行明确授权；
- 尚未完成从 `stage2-v1.0` 的无覆盖干净克隆完整复跑；
- 阶段二没有 GitHub PR 与同伴评审，已记录偏差，不伪造评审意见；
- BC-02 低相关引用、BC-03 A 库切分过细、17 条来源 URL 等质量边界仍待处理；
- 全部未完成项见[阶段二已知边界与后续处理](../docs/stage2-known-boundaries.md)。
