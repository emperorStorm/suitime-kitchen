import axios from 'axios'
import { message } from 'ant-design-vue'
import { API_BASE_URL } from '../config/env'

const TOKEN_KEY = 'suitime_admin_token'
const USER_KEY = 'suitime_admin_user'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setSession(token, user) {
  localStorage.setItem(TOKEN_KEY, token || '')
  localStorage.setItem(USER_KEY, JSON.stringify(user || {}))
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getCurrentUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || '{}')
  } catch (error) {
    return {}
  }
}

const client = axios.create({
  baseURL: API_BASE_URL,
  timeout: 20000
})

client.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && Object.prototype.hasOwnProperty.call(body, 'code')) {
      if (body.code !== 200) {
        throw new Error(body.message || '请求失败')
      }
      return body.data
    }
    return body
  },
  (error) => {
    const text = error?.response?.data?.message || error.message || '请求失败'
    message.error(text)
    return Promise.reject(new Error(text))
  }
)

export const request = client

export function uploadFile(file, module = 'recipe') {
  const data = new FormData()
  data.append('file', file)
  data.append('module', module)
  return client.post('/api/file/upload', data)
}
