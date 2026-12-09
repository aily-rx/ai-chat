<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import ChatHeader from './components/ChatHeader.vue'
import ChatView from './views/ChatView.vue'
import ExtractView from './views/ExtractView.vue'
import HistoryView from './views/HistoryView.vue'
import KnowledgeView from './views/KnowledgeView.vue'
import LoginView from './views/LoginView.vue'
import RagView from './views/RagView.vue'
import WorkflowView from './views/WorkflowView.vue'
import { checkHealth } from './api/health'
import { USE_MOCK } from './api/config'
import { clearSession, getSession } from './api/auth'

const activeTab = ref('chat')
const status = ref(USE_MOCK ? 'mock' : 'checking')
const session = ref(getSession())
const needsLogin = computed(() => !USE_MOCK && !session.value)

async function refreshHealth() {
  if (USE_MOCK) {
    status.value = 'mock'
    return
  }

  status.value = 'checking'

  try {
    await checkHealth()
    status.value = 'online'
  } catch {
    status.value = 'offline'
  }
}

function handleLogin(data) {
  session.value = {
    username: data?.username || '',
    displayName: data?.displayName || '',
    role: data?.role || '',
  }
  refreshHealth()
}

function handleLogout() {
  clearSession()
  session.value = null
  activeTab.value = 'chat'
  status.value = USE_MOCK ? 'mock' : 'checking'
}

function handleAuthExpired() {
  handleLogout()
}

onMounted(() => {
  window.addEventListener('auth:expired', handleAuthExpired)
  if (!needsLogin.value) {
    refreshHealth()
  }
})

onUnmounted(() => {
  window.removeEventListener('auth:expired', handleAuthExpired)
})
</script>

<template>
  <div class="app-shell">
    <LoginView v-if="needsLogin" @success="handleLogin" />

    <template v-else>
      <ChatHeader
        v-model:active-tab="activeTab"
        :status="status"
        :user="session"
        @refresh="refreshHealth"
        @logout="handleLogout"
      />

      <main class="app-main">
        <ChatView v-show="activeTab === 'chat'" />
        <KnowledgeView v-if="activeTab === 'kb'" />
        <RagView v-show="activeTab === 'rag'" />
        <ExtractView v-show="activeTab === 'extract'" />
        <WorkflowView v-if="activeTab === 'workflow'" />
        <HistoryView v-if="activeTab === 'history'" />
      </main>
    </template>
  </div>
</template>
