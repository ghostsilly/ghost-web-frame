import axios from "axios";
import router from "../router";

/**
 * 登录token的key,token在localStorage中，stores/user.js也要使用
 */
export const TOKEN_KEY = 'ghost-token'
export const REFRESH_TOKEN_KEY = 'ghost-refresh-token'

/** 并发 401 共用同一次刷新，避免把 refreshToken 用掉多次 */
let refreshing = null

const service = axios.create({
    baseURL: '/ghost',
    timeout: 10000,
})

/**
 * 统一处理401错误
 * 处理未授权的请求
 * 清除token，跳转到登录页
 */
function handleUnauthorized() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(REFRESH_TOKEN_KEY)
    const current = router.currentRoute.value
    if (current.name !== 'login') {
        router.push({ name: 'login', query: { redirect: current.fullPath } })
    }
}

function canTryRefresh(config) {
    return !config?.skipRefresh
        && !config?._retry
        && !!localStorage.getItem(REFRESH_TOKEN_KEY)
}

/** access token 的 exp（秒）。解析失败返回 null，交给服务端判断。 */
export function readAccessExp(token) {
    const payload = token?.split('.')[1]
    if (!payload) {
        return null
    }
    try {
        const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'))
        const exp = JSON.parse(json).exp
        return typeof exp === 'number' ? exp : null
    } catch {
        return null
    }
}

export function isAccessTokenExpired(token = localStorage.getItem(TOKEN_KEY)) {
    const exp = readAccessExp(token)
    return exp != null && exp * 1000 <= Date.now()
}

function refreshAccessToken() {
    const refreshToken = localStorage.getItem(REFRESH_TOKEN_KEY)
    if (!refreshing) {
        refreshing = service.post('/auth/refresh', { refreshToken }, {
            skipAuth: true,
            skipAuthRedirect: true,
            skipRefresh: true,
        }).then((data) => {
            if (!data?.token) {
                throw new Error('刷新登录状态失败')
            }
            localStorage.setItem(TOKEN_KEY, data.token)
            if (data.refreshToken) {
                localStorage.setItem(REFRESH_TOKEN_KEY, data.refreshToken)
            }
            return data.token
        }).finally(() => {
            refreshing = null
        })
    }
    return refreshing
}

/** 401 时刷新一次并重放原请求；没有 refreshToken 或刷新失败则去登录页 */
function refreshAndRetry(config) {
    if (!canTryRefresh(config)) {
        if (!config?.skipAuthRedirect) {
            handleUnauthorized()
        }
        return Promise.reject(new Error('登录已过期'))
    }
    config._retry = true
    return refreshAccessToken().then((token) => {
        config.headers.Authorization = `Bearer ${token}`
        return service(config)
    }).catch((error) => {
        if (!config?.skipAuthRedirect) {
            handleUnauthorized()
        }
        return Promise.reject(error)
    })
}
// ==============请求拦截器：自动带上token==============
service.interceptors.request.use(
    async (config) => {
        if (config.skipAuth) {
            return config
        }
        let token = localStorage.getItem(TOKEN_KEY)
        if (token && isAccessTokenExpired(token) && canTryRefresh(config)) {
            try {
                token = await refreshAccessToken()
            } catch (error) {
                if (!config.skipAuthRedirect) {
                    handleUnauthorized()
                }
                return Promise.reject(error)
            }
        }
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    (error) => Promise.reject(error)
)

/**
 * 全局异常处理返回的 message。
 * BusinessException 已是业务文案。Exception / 参数校验把 e.getMessage() 原样放进 message，
 * 这段通常是框架堆栈，按 code=500 收成可展示的提示。
 */
function responseMessage(res) {
    const message = res?.message
    if (!message) {
        return '请求失败'
    }
    if (res.code === 500 && isFrameworkMessage(message)) {
        return friendlyServerMessage(message)
    }
    return message
}

function isFrameworkMessage(message) {
    return message.includes('###')
        || message.includes('Exception')
        || message.startsWith('Validation failed')
}

function friendlyServerMessage(message) {
    if (/Duplicate entry /.test(message)) {
        return '数据已存在'
    }
    const fieldMessage = message.match(/default message \[([^]]+)]/g)
    if (fieldMessage) {
        const texts = fieldMessage.map((item) => item.slice('default message ['.length, -1))
        const unique = [...new Set(texts)]
        if (unique.length) {
            return unique.join('；')
        }
    }
    return '服务器错误'
}

// ===== 响应拦截器：解包 Response + 分流错误 =====
service.interceptors.response.use(
    (response) => {
        const res = response.data

        // 成功：剥掉 {code,message,data} 外壳，直接把 data 交给调用方
        if (res && res.code === 200) {
            return res.data
        }

        // HTTP 200 但业务失败（后端全局异常处理器不改状态码）
        if (res && res.code === 401) {
            return refreshAndRetry(response.config)
        }
        return Promise.reject(new Error(responseMessage(res)))
    },
    (error) => {
        // HTTP 层面的失败，目前主要是 Security 返回的 401
        if (error.response?.status === 401) {
            return refreshAndRetry(error.config)
        }
        const data = error.response?.data
        const message = data && typeof data === 'object'
            ? responseMessage(data)
            : (error.message || '网络异常')
        return Promise.reject(new Error(message))
    }
)

export default service