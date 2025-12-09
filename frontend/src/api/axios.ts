import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 错误码中文映射
const errorCodeMessages: Record<string, string> = {
  'VALIDATION_001': '输入数据验证失败',
  'VALIDATION_002': '数据格式错误',
  'VALIDATION_003': '评分超出范围',
  'VALIDATION_004': '评分范围设置无效',
  'BUSINESS_001': '评估关系已存在',
  'BUSINESS_002': '缺少自我评估关系',
  'BUSINESS_003': '评估令牌已使用',
  'BUSINESS_004': '评估周期未激活',
  'BUSINESS_005': '评估周期已关闭',
  'AUTH_001': '用户名或密码错误',
  'AUTH_002': '令牌无效或已过期',
  'AUTH_003': '账户已锁定',
  'AUTH_004': '未授权访问',
  'RESOURCE_001': '资源未找到',
  'SYSTEM_001': '系统错误，请稍后重试',
  'SYSTEM_002': '邮件发送失败'
}

// 构建详细的错误消息
function buildErrorMessage(data: any): string {
  // 优先使用后端返回的message
  let message = data.message || '请求失败'

  // 如果有错误码，尝试使用中文映射
  if (data.errorCode && errorCodeMessages[data.errorCode]) {
    message = errorCodeMessages[data.errorCode]
  }

  // 如果有详细验证错误，追加显示
  if (data.details && typeof data.details === 'object') {
    const detailMessages = Object.entries(data.details)
      .map(([field, msg]) => `${field}: ${msg}`)
      .join('; ')
    if (detailMessages) {
      message += ` (${detailMessages})`
    }
  }

  // 处理error字段（有些接口手动返回error）
  if (data.error && !data.message) {
    message = data.error
  }

  return message
}

// 响应拦截器
instance.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response

      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
        ElMessage.error('登录已过期，请重新登录')
      } else if (status === 403) {
        ElMessage.error('没有权限访问')
      } else {
        // 使用增强的错误消息构建
        const message = buildErrorMessage(data)
        ElMessage.error(message)
      }
    } else {
      ElMessage.error('网络错误，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default instance
