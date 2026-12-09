<script setup>
import { ref } from 'vue'
import { login } from '../api/auth'

const emit = defineEmits(['success'])

const username = ref('admin')
const password = ref('')
const loading = ref(false)
const error = ref(null)

async function submit() {
  if (loading.value) {
    return
  }
  error.value = null
  loading.value = true
  try {
    const data = await login(username.value.trim(), password.value)
    emit('success', data)
  } catch (caught) {
    error.value = caught
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-shell">
    <section class="login-card">
      <div class="login-brand">
        <span class="login-mark">AI</span>
        <div>
          <h1>AI 公文助手</h1>
          <p>工程化阶段 · 登录后使用工作流与历史记录</p>
        </div>
      </div>

      <form class="login-form" @submit.prevent="submit">
        <label class="login-field">
          <span>用户名</span>
          <input
            v-model="username"
            type="text"
            autocomplete="username"
            placeholder="请输入用户名"
            required
          />
        </label>
        <label class="login-field">
          <span>密码</span>
          <input
            v-model="password"
            type="password"
            autocomplete="current-password"
            placeholder="请输入密码"
            required
          />
        </label>

        <div v-if="error" class="error-card" role="alert">
          <strong>{{ error.message }}</strong>
          <span v-if="error.traceId" class="mono">traceId：{{ error.traceId }}</span>
        </div>

        <button type="submit" class="primary-button login-submit" :disabled="loading">
          {{ loading ? '登录中…' : '登录' }}
        </button>
      </form>

      <p class="login-hint">账号由管理员在数据库中配置，令牌有效期 8 小时。</p>
    </section>
  </div>
</template>

<style scoped>
.login-shell {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
}

.login-card {
  width: min(420px, 100%);
  padding: 28px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  background: var(--surface);
  box-shadow: var(--shadow-md);
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 22px;
}

.login-mark {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: var(--accent);
  color: #fff;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.login-brand h1 {
  font-size: 18px;
  line-height: 1.3;
}

.login-brand p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
}

.login-form {
  display: grid;
  gap: 14px;
}

.login-field {
  display: grid;
  gap: 6px;
  color: var(--muted);
  font-size: 12.5px;
}

.login-field input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--line-strong);
  border-radius: var(--radius-sm);
  background: var(--surface-muted);
  color: var(--ink);
  font-size: 14px;
}

.login-field input:focus-visible {
  outline: 2px solid var(--accent);
  outline-offset: 1px;
}

.login-submit {
  width: 100%;
  margin-top: 4px;
}

.login-hint {
  margin-top: 16px;
  color: var(--muted);
  font-size: 11.5px;
  text-align: center;
}
</style>
