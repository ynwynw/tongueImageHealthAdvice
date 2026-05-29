const app = getApp()

// 统一请求超时（毫秒），避免前端长时间无响应。
const REQUEST_TIMEOUT = 15000

// 统一整理错误对象，保证页面提示文案稳定可用。
function normalizeError(error) {
  if (!error) {
    return { detail: '请求失败，请稍后重试' }
  }
  if (typeof error === 'string') {
    return { detail: error }
  }
  if (error.errMsg && error.errMsg.includes('timeout')) {
    return { ...error, detail: '请求超时，请确认后端服务是否启动' }
  }
  if (typeof error === 'object') {
    const detail = error.detail || error.message || Object.values(error).find((value) => typeof value === 'string')
    return { ...error, detail: detail || '请求失败，请稍后重试' }
  }
  return { detail: error.errMsg || '网络异常，请稍后重试' }
}


// 统一封装请求，自动注入 Token，方便页面复用。
function request({ url, method = 'GET', data = {}, header = {} }) {
  const token = wx.getStorageSync('token') || app.globalData.token || ''
  return new Promise((resolve, reject) => {
    const requestUrl = `${app.globalData.baseUrl}${url}`
    wx.request({
      url: requestUrl,
      method,
      data,
      timeout: REQUEST_TIMEOUT,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Token ${token}` } : {}),
        ...header,
      },
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          // 微信小程序会自动解析 JSON，但可能需要处理编码
          // 如果 res.data 是字符串，尝试重新解析
          let data = res.data
          if (typeof data === 'string') {
            try {
              data = JSON.parse(data)
            } catch (e) {
              console.error('JSON parse error:', e)
            }
          }
          // 调试：打印返回数据的前100个字符
          console.log('Response data sample:', JSON.stringify(data).substring(0, 200))
          resolve(data)
          return
        }
        reject(normalizeError(res.data || { detail: `请求失败(${res.statusCode})` }))
      },
      fail: (error) => {
        console.error('miniapp request fail =>', requestUrl, error)
        reject(normalizeError(error))
      },
    })
  })
}

function uploadTongueImage(filePath) {
  const token = wx.getStorageSync('token') || app.globalData.token || ''
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: `${app.globalData.baseUrl}/tongue-records`,
      filePath,
      name: 'original_image',
      timeout: REQUEST_TIMEOUT,
      header: token ? { Authorization: `Token ${token}` } : {},
      success: (res) => {
        let data = {}
        try {
          data = JSON.parse(res.data)
        } catch (error) {
          data = { detail: '服务返回数据格式异常' }
        }
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(data)
          return
        }
        reject(normalizeError(data || { detail: `上传失败(${res.statusCode})` }))
      },
      fail: (error) => reject(normalizeError(error)),
    })
  })
}

module.exports = {
  request,
  uploadTongueImage,
}
