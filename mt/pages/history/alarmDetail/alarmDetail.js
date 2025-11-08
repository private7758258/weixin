const app = getApp()
const { get, put, API } = require("../../../utils/request.js");
Page({
  data: {
    alarmInfo: null,       // 告警详情数据
    isLoading: true,       // 加载状态
    timeStats: {           // 时间统计
      alarmToArrive: '',   // 告警到上门时间
      handleToComplete: '' // 处理到完成时间
    },
    error: false           // 是否加载错误
  },

  onLoad(options) {
    // 检查是否有告警ID参数
    console.log(options.id)
    if (!options.id) {
      this.setData({
        isLoading: false,
        error: true
      })
      return
    }
    
    // 加载告警详情
    this.loadAlarmDetail(options.id)
  },

  // 加载告警详情数据
  loadAlarmDetail(alarmId) {
    this.setData({ isLoading: true })
    get(API.getDetailAlarmHistory+'/'+alarmId).then((resData) => {
      this.setData({
          timeStats: {           // 时间统计
            alarmToArrive: resData.alarm.arriveTime,   // 告警到上门时间
            handleToComplete: resData.alarm.onSiteTime // 处理到完成时间
          },
          alarmInfo: resData.alarm,
          images: resData.images,
          timelines: resData.timelines,
          isLoading: false,
          error: false
      })
      console.log(this.data.timeStats)
    })
    // 模拟网络请求
    // setTimeout(() => {
    //   try {
    //     // 从全局数据中查找对应ID的告警记录
    //     console.log(app.globalData.alarmHistory)
    //     const alarmData = app.globalData.alarmHistory.find(item => item.id == alarmId)
        
    //     if (!alarmData) {
    //       throw new Error('未找到告警记录')
    //     }

    //     // 计算各阶段时间
    //     const timeStats = this.calculateTimeStats(
    //       alarmData.alarmTime,
    //       alarmData.handleStartTime,
    //       alarmData.arriveTime,
    //       alarmData.completeTime
    //     )

    //     // 更新数据
    //     this.setData({
    //       alarmInfo: alarmData,
    //       timeStats: timeStats,
    //       isLoading: false,
    //       error: false
    //     })
    //   } catch (err) {
    //     console.error('加载告警详情失败:', err)
    //     this.setData({
    //       isLoading: false,
    //       error: true
    //     })
    //   }
    // }, 1000)
  },

  // 计算时间差
  calculateTimeStats(alarmTime, handleStartTime, arriveTime, completeTime) {
    // 初始化结果
    const result = {
      alarmToArrive: '--',
      handleToComplete: '--'
    }
    
    // 检查是否有足够的时间数据
    if (!alarmTime || !handleStartTime || !arriveTime || !completeTime) {
      return result
    }

    // 转换为时间戳
    const alarmTimestamp = new Date(alarmTime).getTime()
    const handleStartTimestamp = new Date(handleStartTime).getTime()
    const arriveTimestamp = new Date(arriveTime).getTime()
    const completeTimestamp = new Date(completeTime).getTime()

    // 计算差值（分钟）
    const alarmToArriveMinutes = Math.round((arriveTimestamp - alarmTimestamp) / 60000)
    const handleToCompleteMinutes = Math.round((completeTimestamp - handleStartTimestamp) / 60000)

    // 格式化显示
    result.alarmToArrive = this.formatDuration(alarmToArriveMinutes)
    result.handleToComplete = this.formatDuration(handleToCompleteMinutes)
    
    return result
  },

  // 格式化时长显示
  formatDuration(minutes) {
    if (minutes < 60) {
      return `${minutes} 分钟`
    } else {
      const hours = Math.floor(minutes / 60)
      const mins = minutes % 60
      return `${hours}小时${mins}分钟`
    }
  },

  // 预览图片
  previewImage(e) {
    const index = e.currentTarget.dataset.index
    if (this.data.alarmInfo && this.data.alarmInfo.images) {
      wx.previewImage({
        current: this.data.alarmInfo.images[index],
        urls: this.data.alarmInfo.images
      })
    }
  },

  // 拨打电话
  makeCall() {
    if (this.data.alarmInfo && this.data.alarmInfo.handlerPhone) {
      wx.makePhoneCall({
        phoneNumber: this.data.alarmInfo.handlerPhone,
        fail: (err) => {
          console.error('拨打电话失败:', err)
          wx.showToast({
            title: '拨打电话失败',
            icon: 'none'
          })
        }
      })
    }
  },

  // 返回上一页
  goBack() {
    wx.navigateBack()
  },

  // 重新加载
  reloadData() {
    const pages = getCurrentPages()
    const currentPage = pages[pages.length - 1]
    const alarmId = currentPage.options.id
    this.loadAlarmDetail(alarmId)
  }
})
    