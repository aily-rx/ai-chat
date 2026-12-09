<script setup>
import { onMounted, ref } from 'vue'
import { getTask, listTasks } from '../api/tasks'

const items = ref([])
const total = ref(0)
const pages = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const error = ref(null)
const detail = ref(null)
const detailLoading = ref(false)
const detailError = ref(null)

const statusLabels = {
  RUNNING: '运行中',
  WAITING_CONFIRM: '待确认',
  RETRYING: '重新生成中',
  SUCCEEDED: '已通过',
  FAILED: '失败',
  REJECTED: '已驳回',
}

const statusTones = {
  SUCCEEDED: 'badge--success',
  FAILED: 'badge--danger',
  REJECTED: 'badge--danger',
  WAITING_CONFIRM: 'badge--pending',
  RETRYING: 'badge--pending',
  RUNNING: 'badge--pending',
}

async function load() {
  if (loading.value) return
  loading.value = true
  error.value = null
  try {
    const data = await listTasks({ page: page.value, size })
    items.value = Array.isArray(data?.items) ? data.items : []
    total.value = data?.total || 0
    pages.value = data?.pages || 0
  } catch (caught) {
    error.value = caught
    items.value = []
    total.value = 0
    pages.value = 0
  } finally {
    loading.value = false
  }
}

async function openDetail(runId) {
  if (detailLoading.value) return
  detailLoading.value = true
  detailError.value = null
  detail.value = null
  try {
    detail.value = await getTask(runId)
  } catch (caught) {
    detailError.value = caught
  } finally {
    detailLoading.value = false
  }
}

function closeDetail() {
  detail.value = null
  detailError.value = null
}

function goPage(nextPage) {
  if (nextPage < 1 || (pages.value && nextPage > pages.value) || nextPage === page.value) return
  page.value = nextPage
  closeDetail()
  load()
}

function formatTime(value) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  return date.toLocaleString('zh-CN', { hour12: false })
}

function formatJson(value) {
  try {
    return JSON.stringify(value || {}, null, 2)
  } catch {
    return String(value)
  }
}

onMounted(load)
</script>

<template>
  <section class="history-view">
    <div class="history-toolbar">
      <div>
        <h2>历史任务</h2>
        <p class="panel-hint">仅展示当前登录用户持久化的公文工作流记录。</p>
      </div>
      <button type="button" class="ghost-button" :disabled="loading" @click="load">
        {{ loading ? '刷新中…' : '刷新' }}
      </button>
    </div>

    <div v-if="error" class="error-card" role="alert">
      <strong>{{ error.message }}</strong>
      <span v-if="error.traceId" class="mono">traceId：{{ error.traceId }}</span>
    </div>

    <div v-if="!loading && items.length === 0" class="empty-state">
      暂无历史任务。发起一次公文工作流并完成人工确认后，记录会出现在这里。
    </div>

    <div v-else class="history-list">
      <article v-for="item in items" :key="item.runId" class="history-item">
        <div class="history-item__main">
          <div class="history-item__title">
            <strong>{{ item.title || '未命名任务' }}</strong>
            <span :class="['badge', statusTones[item.status] || 'badge--pending']">
              {{ statusLabels[item.status] || item.status }}
            </span>
          </div>
          <div class="history-item__meta">
            <span>创建：{{ formatTime(item.createdAt) }}</span>
            <span>更新：{{ formatTime(item.updatedAt) }}</span>
          </div>
          <div class="history-item__ids mono">
            <span>runId：{{ item.runId }}</span>
            <span v-if="item.traceId">traceId：{{ item.traceId }}</span>
          </div>
        </div>
        <button type="button" class="ghost-button" @click="openDetail(item.runId)">查看详情</button>
      </article>
    </div>

    <div v-if="pages > 1" class="history-pager">
      <button type="button" class="ghost-button" :disabled="page <= 1 || loading" @click="goPage(page - 1)">
        上一页
      </button>
      <span>第 {{ page }} / {{ pages }} 页 · 共 {{ total }} 条</span>
      <button type="button" class="ghost-button" :disabled="page >= pages || loading" @click="goPage(page + 1)">
        下一页
      </button>
    </div>

    <div v-if="detailLoading || detailError || detail" class="history-detail" @click.self="closeDetail">
      <section class="history-detail__card">
        <header class="history-detail__header">
          <div>
            <h3>{{ detail?.document?.title || '任务详情' }}</h3>
            <p class="panel-hint">runId：<span class="mono">{{ detail?.runId || '' }}</span></p>
          </div>
          <button type="button" class="ghost-button" @click="closeDetail">关闭</button>
        </header>

        <p v-if="detailLoading" class="panel-hint">加载中…</p>
        <div v-if="detailError" class="error-card" role="alert">
          <strong>{{ detailError.message }}</strong>
          <span v-if="detailError.traceId" class="mono">traceId：{{ detailError.traceId }}</span>
        </div>

        <template v-if="detail">
          <div class="history-detail__meta">
            <span :class="['badge', statusTones[detail.status] || 'badge--pending']">
              {{ statusLabels[detail.status] || detail.status }}
            </span>
            <span>traceId：<span class="mono">{{ detail.traceId }}</span></span>
            <span>创建：{{ formatTime(detail.createdAt) }}</span>
            <span>更新：{{ formatTime(detail.updatedAt) }}</span>
          </div>

          <div class="history-detail__section">
            <h4>草稿</h4>
            <pre>{{ detail.draft || detail.answer || '无内容' }}</pre>
          </div>

          <div v-if="detail.confirmation" class="history-detail__section">
            <h4>人工确认</h4>
            <p>动作：{{ detail.confirmation.action }}</p>
            <p>traceId：<span class="mono">{{ detail.confirmation.traceId }}</span></p>
          </div>

          <div class="history-detail__section">
            <h4>工具结果</h4>
            <pre>{{ formatJson(detail.toolResults) }}</pre>
          </div>

          <div v-if="detail.nodes?.length" class="history-detail__section">
            <h4>节点</h4>
            <ul class="history-node-list">
              <li v-for="node in detail.nodes" :key="`${node.nodeId}-${node.status}`">
                <span>{{ node.name || node.nodeId }}</span>
                <span class="panel-hint">{{ node.type }} · {{ node.status }}</span>
              </li>
            </ul>
          </div>
        </template>
      </section>
    </div>
  </section>
</template>

<style scoped>
.history-view {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
  overflow: auto;
  padding: 20px clamp(16px, 4vw, 40px) 32px;
}

.history-toolbar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.history-toolbar h2 {
  font-size: 18px;
  line-height: 1.3;
}

.history-list {
  display: grid;
  gap: 12px;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
}

.history-item__main {
  display: grid;
  gap: 5px;
  min-width: 0;
}

.history-item__title {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.history-item__meta,
.history-item__ids {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: var(--muted);
  font-size: 12px;
}

.history-item__ids {
  font-size: 11px;
}

.history-pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: var(--muted);
  font-size: 12px;
}

.history-detail {
  position: fixed;
  inset: 0;
  z-index: 30;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(23, 33, 43, 0.38);
}

.history-detail__card {
  width: min(760px, 100%);
  max-height: 86vh;
  overflow: auto;
  padding: 22px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  background: var(--surface);
  box-shadow: var(--shadow-md);
}

.history-detail__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 12px;
}

.history-detail__header h3 {
  font-size: 16px;
}

.history-detail__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
  color: var(--muted);
  font-size: 12px;
}

.history-detail__section {
  margin-top: 14px;
}

.history-detail__section h4 {
  margin-bottom: 6px;
  font-size: 13px;
}

.history-detail__section pre {
  margin: 0;
  padding: 12px;
  max-height: 240px;
  overflow: auto;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface-muted);
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 12px;
  line-height: 1.6;
}

.history-node-list {
  margin: 0;
  padding-left: 18px;
  font-size: 12.5px;
}

.history-node-list li {
  margin-bottom: 4px;
}

@media (max-width: 720px) {
  .history-item {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
