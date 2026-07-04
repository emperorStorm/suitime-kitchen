import { API_BASE_URL } from '../config/env'

const TOKEN_KEY = 'suitime_token'

export function getToken() {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function setToken(token) {
  uni.setStorageSync(TOKEN_KEY, token || '')
}

export function request(options) {
  const token = getToken()
  return new Promise((resolve, reject) => {
    uni.request({
      url: API_BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        Authorization: token ? `Bearer ${token}` : '',
        ...(options.header || {})
      },
      success(res) {
        const body = res.data || {}
        if (body.code && body.code !== 200) {
          reject(new Error(body.message || '请求失败'))
          return
        }
        resolve(body.data === undefined ? body : body.data)
      },
      fail(err) {
        reject(new Error(err.errMsg || '网络请求失败'))
      }
    })
  })
}

export function uploadFile(path, module = 'recipe') {
  const token = getToken()
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: API_BASE_URL + '/api/file/upload',
      filePath: path,
      name: 'file',
      formData: { module },
      header: { Authorization: token ? `Bearer ${token}` : '' },
      success(res) {
        const body = JSON.parse(res.data || '{}')
        if (body.code && body.code !== 200) {
          reject(new Error(body.message || '上传失败'))
          return
        }
        resolve(body.data)
      },
      fail(err) {
        reject(new Error(err.errMsg || '上传失败'))
      }
    })
  })
}
