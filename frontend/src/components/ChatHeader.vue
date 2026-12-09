<script setup>
import { computed } from 'vue'

const props = defineProps({
  activeTab: {
    type: String,
    required: true,
  },
  status: {
    type: String,
    default: 'checking',
  },
  user: {
    type: Object,
    default: null,
  },
})

defineEmits(['update:activeTab', 'refresh', 'logout'])

const userName = computed(() => props.user?.displayName || props.user?.username || '')

const statusLabel = computed(() => {
  const labels = {
    checking: '检查中…',
    online: '后端正常',
    offline: '后端离线',
    mock: '演示模式',
  }

  return labels[props.status] || '未知状态'
})
</script>

<template>
  <header class="app-header">
    <div class="brand">
      <span class="brand-mark">AI</span>
      <div>
        <h1>AI 公文助手</h1>
        <p>阶段二 · 知识库、RAG 问答、结构化抽取与公文工作流</p>
      </div>
    </div>

    <nav class="tabs" aria-label="功能切换">
      <button
        type="button"
        :class="['tab-button', { active: activeTab === 'chat' }]"
        :aria-pressed="activeTab === 'chat'"
        @click="$emit('update:activeTab', 'chat')"
      >
        流式对话
      </button>
      <button
        type="button"
        :class="['tab-button', { active: activeTab === 'kb' }]"
        :aria-pressed="activeTab === 'kb'"
        @click="$emit('update:activeTab', 'kb')"
      >
        知识库
      </button>
      <button
        type="button"
        :class="['tab-button', { active: activeTab === 'rag' }]"
        :aria-pressed="activeTab === 'rag'"
        @click="$emit('update:activeTab', 'rag')"
      >
        知识库问答
      </button>
      <button
        type="button"
        :class="['tab-button', { active: activeTab === 'extract' }]"
        :aria-pressed="activeTab === 'extract'"
        @click="$emit('update:activeTab', 'extract')"
      >
        结构化抽取
      </button>
      <button
        type="button"
        :class="['tab-button', { active: activeTab === 'workflow' }]"
        :aria-pressed="activeTab === 'workflow'"
        @click="$emit('update:activeTab', 'workflow')"
      >
        公文工作流
      </button>
      <button
        type="button"
        :class="['tab-button', { active: activeTab === 'history' }]"
        :aria-pressed="activeTab === 'history'"
        @click="$emit('update:activeTab', 'history')"
      >
        历史记录
      </button>
    </nav>

    <div class="header-actions">
      <div v-if="user" class="header-user">
        <span class="header-user__name">{{ userName }}</span>
        <button type="button" class="link-button" @click="$emit('logout')">退出</button>
      </div>
      <button
        type="button"
        class="status-button"
        :title="`当前状态：${statusLabel}，点击刷新`"
        @click="$emit('refresh')"
      >
        <span :class="['status-dot', `status-dot--${status}`]"></span>
        <span>{{ statusLabel }}</span>
      </button>
    </div>
  </header>
</template>

<style scoped>
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.header-user {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--muted);
}

.header-user__name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
