const app = getApp()

Page({
  data: {
    searchKeyword: '',
    searchResult: [],
    hotProperties: [
      {
        id: 1,
        name: '阳光花园物业服务中心',
        address: '北京市朝阳区阳光花园1号楼底商',
        phone: '010-12345678',
        workTime: '08:00-20:00'
      },
      {
        id: 2,
        name: '幸福家园物业管理处',
        address: '北京市海淀区幸福家园3号楼101',
        phone: '010-87654321',
        workTime: '08:00-20:00'
      },
      {
        id: 3,
        name: '和谐小区物业服务中心',
        address: '北京市西城区和谐小区5号楼底商',
        phone: '010-11223344',
        workTime: '08:00-20:00'
      }
    ]
  },

  onLoad() {
    // 页面加载时检查是否已有绑定的物业
    if (app.globalData.propertyInfo && app.globalData.propertyInfo.id) {
      wx.showModal({
        title: '已绑定物业',
        content: `您已绑定${app.globalData.propertyInfo.name}，是否需要重新绑定？`,
        success: (res) => {
          if (!res.confirm) {
            wx.navigateBack()
          }
        }
      })
    }
  },

  // 搜索输入
  onSearchInput(e) {
    this.setData({
      searchKeyword: e.detail.value
    })
  },

  // 清空搜索
  clearSearch() {
    this.setData({
      searchKeyword: '',
      searchResult: []
    })
  },

  // 搜索物业
  searchProperty() {
    if (!this.data.searchKeyword.trim()) {
      wx.showToast({
        title: '请输入搜索关键词',
        icon: 'none'
      })
      return
    }

    // 模拟搜索接口请求
    wx.showLoading({
      title: '搜索中...'
    })

    setTimeout(() => {
      // 实际应用中这里应该是接口返回的结果
      const result = this.data.hotProperties.filter(item => 
        item.name.includes(this.data.searchKeyword) || 
        item.address.includes(this.data.searchKeyword)
      )

      this.setData({
        searchResult: result
      })

      wx.hideLoading()
    }, 800)
  },

  // 获取当前位置
  getLocation() {
    wx.showLoading({
      title: '获取位置中...'
    })

    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        wx.hideLoading()
        // 模拟根据位置获取附近物业
        wx.showToast({
          title: '已获取附近物业',
          icon: 'success'
        })

        // 实际应用中这里应该调用接口根据经纬度获取附近物业
        // 这里简单使用热门物业数据作为示例
        this.setData({
          searchResult: this.data.hotProperties
        })
      },
      fail: (err) => {
        wx.hideLoading()
        wx.showToast({
          title: '获取位置失败，请手动搜索',
          icon: 'none'
        })
        console.log('获取位置失败：', err)
      }
    })
  },

  // 选择物业
  selectProperty(e) {
    const selectedProperty = e.currentTarget.dataset.item
    
    wx.showModal({
      title: '绑定物业',
      content: `确定要绑定 ${selectedProperty.name} 吗？`,
      success: (res) => {
        if (res.confirm) {
          // 保存到全局数据
          app.globalData.propertyInfo = selectedProperty
          
          // 返回上一页
          wx.navigateBack()
          
          wx.showToast({
            title: '物业绑定成功',
            icon: 'success'
          })
        }
      }
    })
  },

  // 跳转到手动编辑页面
  navigateToEdit() {
    wx.navigateTo({
      url: '/pages/editProperty/editProperty'
    })
  }
})
