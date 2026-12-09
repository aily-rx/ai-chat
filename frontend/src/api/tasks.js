import { API_BASE } from './config'
import { authHeaders, notifyIfUnauthorized } from './auth'

async function request(path) {
  let response
  try {
    response = await fetch(`${API_BASE}${path}`, {
      cache: 'no-store',
      headers: authHeaders({ Accept: 'application/json' }),
    })
  } catch (caught) {
    const error = new Error('无法连接后端，请确认服务已启动')
    error.code = 'NETWORK'
    error.cause = caught
    throw error
  }

  notifyIfUnauthorized(response)

  let payload = null
  try {
    payload = await response.json()
  } catch {
    payload = null
  }

  if (!response.ok || !payload || payload.code !== 0) {
    const error = new Error(payload?.message || `请求失败（HTTP ${response.status}）`)
    error.code = payload?.code ?? response.status
    error.traceId = payload?.traceId || ''
    throw error
  }

  return payload.data
}

export async function listTasks({ page = 1, size = 10 } = {}) {
  return request(`/tasks?page=${encodeURIComponent(page)}&size=${encodeURIComponent(size)}`)
}

export async function getTask(runId) {
  return request(`/tasks/${encodeURIComponent(runId)}`)
}
