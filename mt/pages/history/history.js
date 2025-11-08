const app = getApp()
const { get, put, API } = require("../../utils/request.js");
Page({
  data: {
    // 告警列表数据
    alarmList: [],
    // 筛选条件
    filter: {
      type: 0, // 告警类型 0/1/2
      startTime: '', // 开始时间
      endTime: '' // 结束时间
    },
    // 页面状态
    isLoading: false,
    hasMoreData: true,
    currentPage: 1,
    totalCount: 0,
    maxDate: '' // 最大可选日期（当前日期）
  },

  onLoad() {
    // 初始化日期
    const now = new Date()
    const maxDate = this.formatDate(now)
    
    // 默认查询最近7天
    const startDate = new Date()
    startDate.setDate(startDate.getDate() - 7)
    
    this.setData({
      'filter.startTime': this.formatDate(startDate),
      'filter.endTime': maxDate,
      maxDate: maxDate
    })
    
    // 加载数据
    this.loadAlarmHistory(true)
  },

  onShow() {
    // 页面显示时刷新数据
    if (this.data.currentPage === 1) {
      this.loadAlarmHistory(true)
    }
  },

  // 格式化日期为yyyy-mm-dd
  formatDate(date) {
    return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
  },

  // 格式化日期时间为yyyy-mm-dd hh:mm:ss
  formatDateTime(date) {
    return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}:${date.getSeconds().toString().padStart(2, '0')}`
  },

  // 加载告警历史记录
  loadAlarmHistory(reset = false) {
    if (reset) {
      get(API.getAlarmHistory+'?status='+this.data.filter.type+
                              '&startTime='+this.data.filter.startTime+
                              '&endTime='+this.data.filter.endTime
      )
      .then((resData) => {
         // 保存到全局
         app.globalData.alarmHistory =resData
        this.setData({
          totalCount: resData.length,
          alarmList: resData,
          hasMoreData: true
        })
      })
    }
    
    if (!this.data.hasMoreData || this.data.isLoading) {
      return
    }
    
    this.setData({ isLoading: true })
  },

  // 切换告警类型筛选
  onChangeType(e) {
    this.setData({
      'filter.type': e.currentTarget.dataset.type
    }, () => {
      this.loadAlarmHistory(true)
    })
  },

  // 开始日期变更
  onStartDateChange(e) {
    const newStartDate = e.detail.value
    let { endTime } = this.data.filter
    
    // 确保开始日期不晚于结束日期
    if (newStartDate > endTime) {
      endTime = newStartDate
    }
    
    this.setData({
      'filter.startTime': newStartDate,
      'filter.endTime': endTime
    }, () => {
      this.loadAlarmHistory(true)
    })
  },

  // 结束日期变更
  onEndDateChange(e) {
    const newEndDate = e.detail.value
    let { startTime } = this.data.filter
    
    // 确保结束日期不早于开始日期
    if (newEndDate < startTime) {
      startTime = newEndDate
    }
    
    this.setData({
      'filter.startTime': startTime,
      'filter.endTime': newEndDate
    }, () => {
      this.loadAlarmHistory(true)
    })
  },

  // 清空筛选条件
  clearFilters() {
    const now = new Date()
    const maxDate = this.formatDate(now)
    
    // 默认查询最近7天
    const startDate = new Date()
    startDate.setDate(startDate.getDate() - 7)
    
    this.setData({
      filter: {
        type: '0',
        startTime: this.formatDate(startDate),
        endTime: maxDate
      }
    }, () => {
      this.loadAlarmHistory(true)
    })
  },

  // 查看详情
  viewDetail(e) {
    const alarmId = e.currentTarget.dataset.id
    console.log(alarmId)
    wx.navigateTo({
      url: `/pages/history/alarmDetail/alarmDetail?id=${alarmId}`
    })
  },

  // 预览图片
  previewImage(e) {
    const { item, index } = e.currentTarget.dataset
    wx.previewImage({
      current: item[index],
      urls: item
    })
  },

  // 阻止事件冒泡
  stopPropagation(e) {
    e.stopPropagation()
  },

  // 处理图片加载错误
  handleImageError(e) {
    // 当图片加载失败时，使用备用网络图片
    const imgElement = e.currentTarget;
    if (!imgElement.dataset.errorReplaced) {
      imgElement.dataset.errorReplaced = true;
      imgElement.src = "https://picsum.photos/seed/backupimg/300/200";
    }
  },

  // 加载更多
  loadMore() {
    this.loadAlarmHistory()
  },

  // 清空历史记录
  clearHistory() {
    wx.showModal({
      title: '确认清空',
      content: '确定要清空所有告警历史记录吗？此操作不可恢复。',
      confirmColor: '#ff4d4f',
      success: (res) => {
        if (res.confirm) {
          app.globalData.alarmHistory = []
          this.setData({
            alarmList: [],
            totalCount: 0
          })
          wx.showToast({
            title: '已清空历史记录',
            icon: 'success'
          })
        }
      }
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadAlarmHistory(true)
    wx.stopPullDownRefresh()
  },

  // 上拉加载更多
  onReachBottom() {
    this.loadAlarmHistory()
  }
})
    