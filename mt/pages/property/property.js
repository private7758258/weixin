// pages/property/property.js
const app = getApp()

Page({
  data: {
    propertyInfo: {}
  },

  onLoad() {
    this.setData({
      propertyInfo: app.globalData.propertyInfo
    })
  },

  // 拨打物业电话
  callProperty() {
    wx.makePhoneCall({
      phoneNumber: this.data.propertyInfo.phone
    })
  },

  // 打开地图导航
  openLocation() {
    // 实际项目中应该使用物业的真实坐标
    wx.openLocation({
      latitude: 23.1291, // 示例纬度
      longitude: 113.2644, // 示例经度
      name: this.data.propertyInfo.name,
      address: this.data.propertyInfo.address
    })
  },

  // 通知物业上门查看
  notifyProperty() {
    const that = this
    
    wx.showModal({
      title: '通知物业',
      content: `确定要通知${this.data.propertyInfo.name}上门查看老人情况吗？`,
      success(res) {
        if (res.confirm) {
          // 实际项目中这里会调用接口通知物业
          wx.showToast({
            title: '已通知物业',
            icon: 'success'
          })
          
          // 同时可以拨打电话确认
          setTimeout(() => {
            that.callProperty()
          }, 1000)
        }
      }
    })
  }
})
