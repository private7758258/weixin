// app.js

App({
  onLaunch() {
    // 初始化云开发环境
    if (!wx.cloud) {
      console.error('请使用 2.2.3 或以上的基础库以使用云能力')
    } else {
      wx.cloud.init({
        traceUser: true,
      })
    }

    // 检查用户是否登录
    wx.getSetting({
      success: res => {
        if (res.authSetting['scope.userInfo']) {
          // 已经授权，可以直接调用 getUserInfo 获取头像昵称
          wx.getUserInfo({
            success: res => {
              this.globalData.userInfo = res.userInfo
              
              // 触发回调
              if (this.userInfoReadyCallback) {
                this.userInfoReadyCallback(res)
              }
            }
          })
        }
      }
    })

    // 全局数据初始化
    this.globalData = {
      userInfo: null,
      emergencyContacts: [],
      propertyInfo: {
        name: "小区物业",
        phone: "020-12345678",
        address: "小区管理处"
      },
      fallDetected: false,
      alertHistory: []
    }
  }
})
