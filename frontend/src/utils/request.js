/*
 * 所属模块：HTTP公共层
 * 文件职责：请求凭据、CSRF、响应与统一错误提示。
 * 对应计划：plan.md 第7.9步。
 * 编写说明：按职责自行编写；当前仅为占位说明。
 */


const BASE_URL = '/api'

// ========== 1. Cookie 读取工具（不用正则版） ==========
function getCookie(name) {
  const cookies = document.cookie.split(';')
  for (let i = 0; i < cookies.length; i++) {
    const cookie = cookies[i].trim()
    if (cookie.startsWith(name + '=')) {
      const value = cookie.substring(name.length + 1)
      return decodeURIComponent(value)
    }
  }
  return null
}

// ========== 2. 获取 CSRF 令牌 ==========
// 默认先看 Cookie；force=true 时强制向后端重新取一次（登录后令牌会更换）
export async function ensureCsrfToken(force = false) {
  let token = force ? null : getCookie('XSRF-TOKEN')
  if (!token) {
    await fetch(`${BASE_URL}/auth/csrf`, {
      method: 'GET',
      credentials: 'include',
    })
    token = getCookie('XSRF-TOKEN')
  }
  return token
}

// ========== 3. 统一提示 ==========
function showToast(message, type = 'error') {
  if (type === 'error') {
    console.error('[请求错误]', message)
    alert(message)
  }
}

// ========== 4. 核心请求方法 ==========
// options.silent = true 时出错不弹提示（例如检查登录状态）
async function request(url, options = {}) {
  const method = (options.method || 'GET').toUpperCase()
  const isWrite = ['POST', 'PUT', 'DELETE', 'PATCH'].includes(method)
  const silent = options.silent === true

  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  }

  if (isWrite) {
    const token = await ensureCsrfToken()
    if (token) {
      headers['X-XSRF-TOKEN'] = token
    }
  }
  const response = await fetch(`${BASE_URL}${url}`, {
    ...options,
    method,
    headers,
    credentials: 'include',
    body: options.body ? JSON.stringify(options.body) : undefined,
  })

  let result
  try {
    result = await response.json()
  } catch {
    const err = new Error(`请求失败（HTTP ${response.status}）`)
    err.code = response.status
    if (!silent) showToast(err.message)
    throw err
  }

  if (result.code !== 200) {
    const err = new Error(result.message || `请求失败（code: ${result.code}）`)
    err.code = result.code
    err.data = result.data
    if (!silent) showToast(err.message)
    throw err
  }

  return result.data
}

// ========== 5. 对外暴露的便捷方法 ==========
export const http = {
  get: (url, params, options = {}) => {
    // 过滤 null、undefined 和空字符串，避免拼出 courseId=undefined 这样的参数
    const query = params
      ? '?' + new URLSearchParams(
          Object.entries(params).filter(([, v]) => v !== null && v !== undefined && v !== ''),
        ).toString()
      : ''
    return request(url + query, { method: 'GET', ...options })
  },
  post: (url, body) => request(url, { method: 'POST', body }),
  put: (url, body) => request(url, { method: 'PUT', body }),
  delete: (url, body) => request(url, { method: 'DELETE', body }),
}

export default http