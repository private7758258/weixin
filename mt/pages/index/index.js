// pages/index/index.js
const app = getApp()
const { get, put, API } = require("../../utils/request.js");
Page({
  data: {
    isNormal: true,
    lastUpdateTime: "刚刚",
    contactCount: 0,
    propertyInfo: []
  },

  onLoad() {
    // 初始化数据getEmergencyCount
    get(`${API.getEmergencyContactList}`)
      .then((resData) => {
        this.setData({
          contactCount: resData.length,
          propertyInfo: resData
        })
      })
    get(API.getEmergencyCount)
    
    .then((resData) => {
      console.log(resData)
      this.setData({
        contactCount: resData
      })
    })


    // 模拟实时监测（实际项目中会对接硬件设备）
    this.startMonitoring()
  },



  // 模拟开始监测
  startMonitoring() {
    // 实际项目中这里会连接硬件设备获取实时数据
    console.log("开始监测老人状态...")
  },

  // 模拟摔倒
  simulateFall() {
    const that = this
    
    wx.showModal({
      title: '测试提醒',
      content: '确定要模拟摔倒测试吗？这将向所有紧急联系人发送告警',
      success(res) {
        if (res.confirm) {
          that.setData({
            isNormal: false,
            lastUpdateTime: that.getCurrentTime()
          })
          get(API.sendAlarmMsg).then((resData) => {})
          // 发送告警
          that.sendAlert("检测到老人摔倒，请立即联系确认情况！")
          
          // 记录告警历史
          that.recordAlertHistory("检测到老人摔倒")
        }
      }
    })
  },

  // 手动求助
  manualHelp() {
    const that = this
    
    this.setData({
      isNormal: false,
      lastUpdateTime: that.getCurrentTime()
    })
    
    // 发送告警
    that.sendAlert("老人手动发起求助，请立即联系确认情况！")
    
    // 记录告警历史
    that.recordAlertHistory("老人手动求助")
  },

  // 取消告警（测试用）
  cancelAlert() {
    this.setData({
      isNormal: true,
      lastUpdateTime: this.getCurrentTime()
    })
    
    wx.showToast({
      title: '告警已取消',
      icon: 'success'
    })
  },

  // 发送告警给紧急联系人
  sendAlert(message) {
    const contacts = this.data.propertyInfo
    
    if (contacts.length === 0) {
      wx.showModal({
        title: '提醒',
        content: '请先添加紧急联系人',
        showCancel: false
      })
      return
    }
    
    // 实际项目中这里会调用微信API或云函数发送消息给紧急联系人
    // 这里使用模拟提示
    console.log(contacts)
    console.log(contacts)
    let contactNames = contacts.map(contact => contact.contactName+"("+contact.contactRelation+")").join('、')
    get(API.sendAlarmMsg)
    .then((resData) => {
    })
    wx.showModal({
      title: '告警已发送',
      content: `已向${contactNames}发送告警信息：${message}`,
      showCancel: false
    })
    
    // 同时可以拨打物业电话
    this.callProperty()
  },

  // 联系物业
  callProperty() {
    const that = this
    wx.showModal({
      title: '联系物业',
      content: `是否需要立即联系物业${app.globalData.propertyInfo.name}上门查看？`,
      success(res) {
        if (res.confirm) {
          wx.makePhoneCall({
            phoneNumber: app.globalData.propertyInfo.phone
          })
        }
      }
    })
  },

  // 记录告警历史
  recordAlertHistory(type) {
    const historyItem = {
      id: Date.now(),
      type: type,
      time: this.getCurrentTime(),
      status: "已处理" // 默认为已处理，实际项目中根据情况更新
    }
    
    app.globalData.alertHistory.unshift(historyItem)
  },

  // 获取当前时间
  getCurrentTime() {
    const date = new Date()
    const hours = date.getHours().toString().padStart(2, '0')
    const minutes = date.getMinutes().toString().padStart(2, '0')
    const seconds = date.getSeconds().toString().padStart(2, '0')
    return `${hours}:${minutes}:${seconds}`
  },

  // 跳转到紧急联系人页面
  goToContacts() {
    wx.navigateTo({
      url: '/pages/settings/contacts/contacts'
    })
  },

  // 跳转到物业联系页面
  goToProperty() {
    wx.navigateTo({
      url: '/pages/property/property'
    })
  }
})
