const { baseUrl } = require('./utils/base-url')

App({
  globalData: {
    baseUrl: 'http://127.0.0.1:8000/api',
    token: '',
    currentRecord: null,
  },
  onLaunch() {
    // 开发者工具走 127.0.0.1；真机走局域网 IP（由脚本自动同步）。
    const systemInfo = wx.getSystemInfoSync()
    if (systemInfo.platform !== 'devtools') {
      this.globalData.baseUrl = baseUrl
    }

    // 启动时打印当前接口地址，便于在开发者工具快速核对。
    console.log('miniapp baseUrl =>', this.globalData.baseUrl)
  },
})
