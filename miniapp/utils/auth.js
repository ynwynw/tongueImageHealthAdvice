function saveLogin(data) {
  wx.setStorageSync('token', data.token)
  wx.setStorageSync('username', data.username || '')
  wx.setStorageSync('role', data.role || 'user')
}

function clearLogin() {
  wx.removeStorageSync('token')
  wx.removeStorageSync('username')
  wx.removeStorageSync('role')
}

function isLoggedIn() {
  return Boolean(wx.getStorageSync('token'))
}

module.exports = {
  saveLogin,
  clearLogin,
  isLoggedIn,
}
