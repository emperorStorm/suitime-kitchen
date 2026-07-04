import { request, setToken } from './request'

export async function login(data) {
  const result = await request({ url: '/api/auth/login', method: 'POST', data })
  setToken(result.token)
  return result
}

export async function register(data) {
  const result = await request({ url: '/api/auth/register', method: 'POST', data })
  setToken(result.token)
  return result
}

export const me = () => request({ url: '/api/auth/me' })
export const bindWechat = (openid) => request({ url: '/api/auth/bind-wechat', method: 'POST', data: { openid } })
