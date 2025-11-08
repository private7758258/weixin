Page({
  data: {
    // 已绑定设备列表
    boundDevices: [],
    // 新设备信息
    deviceId: '',
    deviceName: '',
    deviceLocation: ''
  },

  onLoad() {
    // 页面加载时获取已绑定设备列表
    this.loadBoundDevices();
  },

  // 加载已绑定设备
  loadBoundDevices() {
    // 实际项目中这里应该从服务器获取数据
    // 这里使用模拟数据
    wx.showLoading({
      title: '加载中...'
    });
    
    setTimeout(() => {
      wx.hideLoading();
      this.setData({
        boundDevices: [
          {
            deviceId: 'DEV20230510001',
            name: '客厅烟雾传感器',
            location: '客厅',
            status: 'online'
          },
          {
            deviceId: 'DEV20230510002',
            name: '厨房燃气传感器',
            location: '厨房',
            status: 'offline'
          }
        ]
      });
      
      // 更新设置页面的设备数量
      const pages = getCurrentPages();
      const prevPage = pages[pages.length - 2];
      if (prevPage) {
        prevPage.setData({
          boundDevicesCount: this.data.boundDevices.length
        });
      }
    }, 800);
  },

  // 输入设备ID
  onDeviceIdChange(e) {
    this.setData({
      deviceId: e.detail.value
    });
  },

  // 输入设备名称
  onDeviceNameChange(e) {
    this.setData({
      deviceName: e.detail.value
    });
  },

  // 输入设备位置
  onDeviceLocationChange(e) {
    this.setData({
      deviceLocation: e.detail.value
    });
  },

  // 绑定新设备
  bindNewDevice() {
    const { deviceId, deviceName, deviceLocation } = this.data;
    
    if (!deviceId) {
      wx.showToast({
        title: '请输入设备ID',
        icon: 'none'
      });
      return;
    }
    
    if (!deviceName) {
      wx.showToast({
        title: '请输入设备名称',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({
      title: '绑定中...'
    });
    
    // 模拟绑定设备
    setTimeout(() => {
      wx.hideLoading();
      
      // 检查设备是否已绑定
      const isAlreadyBound = this.data.boundDevices.some(device => device.deviceId === deviceId);
      
      if (isAlreadyBound) {
        wx.showToast({
          title: '该设备已绑定',
          icon: 'none'
        });
        return;
      }
      
      // 添加新设备到列表
      const newDevice = {
        deviceId,
        name: deviceName,
        location: deviceLocation || '未设置',
        status: 'online'
      };
      
      this.data.boundDevices.push(newDevice);
      this.setData({
        boundDevices: this.data.boundDevices,
        deviceId: '',
        deviceName: '',
        deviceLocation: ''
      });
      
      wx.showToast({
        title: '设备绑定成功'
      });
      
      // 更新设置页面的设备数量
      const pages = getCurrentPages();
      const prevPage = pages[pages.length - 2];
      if (prevPage) {
        prevPage.setData({
          boundDevicesCount: this.data.boundDevices.length
        });
      }
    }, 1500);
  },

  // 解除设备绑定
  unbindDevice(e) {
    const deviceId = e.currentTarget.dataset.id;
    
    wx.showModal({
      title: '确认解除绑定',
      content: '确定要解除该设备的绑定吗？',
      success: (res) => {
        if (res.confirm) {
          // 从列表中移除设备
          const newDevices = this.data.boundDevices.filter(device => device.deviceId !== deviceId);
          this.setData({
            boundDevices: newDevices
          });
          
          wx.showToast({
            title: '已解除绑定'
          });
          
          // 更新设置页面的设备数量
          const pages = getCurrentPages();
          const prevPage = pages[pages.length - 2];
          if (prevPage) {
            prevPage.setData({
              boundDevicesCount: this.data.boundDevices.length
            });
          }
        }
      }
    });
  },

  // 扫描设备二维码
  scanDeviceCode() {
    // 调用微信扫码API
    wx.scanCode({
      onlyFromCamera: true,
      success: (res) => {
        // 假设扫描结果是设备ID
        this.setData({
          deviceId: res.result
        });
        
        wx.showToast({
          title: '扫描成功',
          icon: 'success'
        });
      },
      fail: (err) => {
        console.log('扫码失败', err);
        wx.showToast({
          title: '扫码失败',
          icon: 'none'
        });
      }
    });
  }
})
