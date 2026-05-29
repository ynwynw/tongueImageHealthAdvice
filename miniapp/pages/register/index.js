const { request } = require('../../utils/request')

const USERNAME_REGEXP = /^[A-Za-z0-9_]{3,32}$/

Page({
  data: {
    form: { username: '', nickname: '', phone: '', password: '', confirmPassword: '' },
  },
  handleUsernameInput(event) { this.setData({ 'form.username': event.detail.value }) },
  handleNicknameInput(event) { this.setData({ 'form.nickname': event.detail.value }) },
  handlePhoneInput(event) { this.setData({ 'form.phone': event.detail.value }) },
  handlePasswordInput(event) { this.setData({ 'form.password': event.detail.value }) },
  handleConfirmPasswordInput(event) { this.setData({ 'form.confirmPassword': event.detail.value }) },
  async handleRegister() {
    try {
      if (!USERNAME_REGEXP.test(this.data.form.username || '')) {
        wx.showToast({ title: '用户名需为3-32位英文、数字或下划线', icon: 'none' })
        return
      }
      await request({ url: '/auth/register', method: 'POST', data: this.data.form })
      wx.showToast({ title: '注册成功，请登录', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 800)
    } catch (error) {
      wx.showToast({ title: error.username || error.password || error.confirmPassword || error.detail || '注册失败', icon: 'none' })
    }
  },
})
