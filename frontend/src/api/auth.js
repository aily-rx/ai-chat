import { API_BASE } from './config'

const TOKEN_KEY = 'ai_chat_token'
const USER_KEY = 'ai_chat_user'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function getSession() {
  const token = getToken()
  if (!token) {
    return null
  }
  try {
    const user = JSON.parse(localStorage.getItem(USER_KEY) || '{}')
    return { username: user.username || '', displayName: user.displayName || '', role: user.role || '' }
  } catch {
    return { username: '', displayName: '', role: '' }
  }
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function authHeaders(extra = {}) {
  const token = getToken()
  return token ? { ...extra, Authorization: `Bearer ${token}` } : { ...extra }
}

export function notifyIfUnauthorized(response) {
  if (response?.status !== 401) {
    return
  }
  clearSession()
  window.dispatchEvent(new CustomEvent('auth:expired'))
}

export async function login(username, password) {
  let response
  try {
    response = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
    })
  } catch (caught) {
    const error = new Error('无法连接后端，请确认服务已启动')
    error.code = 'NETWORK'
    error.cause = caught
    throw error
  }

  let payload = null
  try {
    payload = await response.json()
  } catch {
    payload = null
  }

  if (!response.ok || !payload || payload.code !== 0) {
    const error = new Error(payload?.message || `登录失败（HTTP ${response.status}）`)
    error.code = payload?.code ?? response.status
    error.traceId = payload?.traceId || ''
    throw error
  }

  const data = payload.data || {}
  localStorage.setItem(TOKEN_KEY, data.token || '')
  localStorage.setItem(USER_KEY, JSON.stringify({
    username: data.username || '',
    displayName: data.displayName || '',
    role: data.role || '',
  }))
  return data
}
