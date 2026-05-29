const app = getApp()
const { request } = require('../../utils/request')

const STATUS_MAP = {
  pending: '待处理',
  processing: '处理中',
  completed: '已完成',
  failed: '失败',
}

function sanitizeShortField(value, fallback) {
  if (!value || /^\?+$/.test(value)) {
    return fallback
  }
  return value
}

function sanitizeLongField(value, fallback) {
  if (!value || /^\?+$/.test(value)) {
    return fallback
  }
  return value
}

function getImageUrl(path, baseUrl) {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }
  return `${baseUrl}/files/${path.replace(/^\.\//, '')}`
}

function normalizeRecord(record, baseUrl) {
  const status = record.status || ''
  return {
    ...record,
    tongue_color: sanitizeShortField(record.tongue_color, '未识别'),
    coating_color: sanitizeShortField(record.coating_color, '未识别'),
    tongue_shape: sanitizeShortField(record.tongue_shape, '未识别'),
    constitution_summary: sanitizeLongField(record.constitution_summary, '本次识别未生成体质解读，请重新采集后再试。'),
    health_interpretation: sanitizeLongField(record.health_interpretation, '本次识别未生成健康解读，请重新采集后再试。'),
    suggestion_text: sanitizeLongField(record.suggestion_text, '本次识别未生成个性化建议，请重新采集后再试。'),
    status_label: STATUS_MAP[status] || status || '未知',
    imageUrl: getImageUrl(record.original_image, baseUrl)
  }
}

Page({
  data: {
    record: {},
  },

  previewImage(event) {
    const url = event.currentTarget.dataset.url
    if (url) {
      wx.previewImage({
        current: url,
        urls: [url]
      })
    }
  },

  async onLoad(options) {
    const baseUrl = app.globalData.baseUrl
    if (app.globalData.currentRecord && String(app.globalData.currentRecord.id) === String(options.id)) {
      this.setData({ record: normalizeRecord(app.globalData.currentRecord, baseUrl) })
      return
    }
    try {
      const data = await request({ url: `/tongue-records/${options.id}` })
      this.setData({ record: normalizeRecord(data, baseUrl) })
    } catch (error) {
      wx.showToast({ title: error.detail || '结果加载失败', icon: 'none' })
    }
  },
})
