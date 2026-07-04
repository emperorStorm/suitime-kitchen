import { request, setSession } from './request'

export async function login(data) {
  const result = await request.post('/api/auth/login', data)
  setSession(result.token, result.user)
  return result
}

export const me = () => request.get('/api/auth/me')
