const app = getApp()
// 1. 引入请求工具类
const { post, API } = require("../../../utils/request.js");
Page({
  data: {
    communityInfo: {
      id:"",
      name: '',       // 小区名称
      address: '',    // 详细地址（地图选择后自动填充）
      building: '',   // 楼栋号
      unit: '',       // 单元号
      room: '',       // 门牌号
      propertyName: '',   //物业名称
      propertyTel: '',   //物业电话
      longitude: 0,   // 经度（地图用）
      latitude: 0     // 纬度（地图用）
    },
    markers: [],      // 地图标记点数组
    isLocating: false,// 是否正在定位
    isSaving: false,  // 是否正在保存
    locationError: '' // 定位错误信息
  },

  onLoad(options) {
    // 关键：通过 options 获取 URL 中携带的 id 参数
    const { id } = options;
    console.log("跳转获取的小区")
    console.log(id)
    //如果传递的id存在，则是编辑功能，如果不存在则是新增功能
       // 3. 如果id存在，赋值给communityInfo.id
       if (id) {
        this.setData({
          "communityInfo.id": id  // 关键：给communityInfo中的id属性赋值
        });
        console.log("已将id赋值给communityInfo：", this.data.communityInfo.id);
        
        // 后续可根据id加载小区详情（编辑场景）
        this.loadCommunityDetail(id);
      } else {
        console.log("无传递的id，为新增场景");
        // 新增场景下，communityInfo.id保持空字符串
      }
  },
  // 加载小区详情（编辑场景使用）
  loadCommunityDetail(id) {
    wx.showLoading({ title: "加载小区详情..." });
    // 调用接口获取详情（示例）
    const { get, API } = require("../../../utils/request.js");
    get(`${API.getCommunityById}/${id}`)
      .then((data) => {
        console.log(data)
        // 不仅赋值id，还可将其他详情字段一并更新到communityInfo
        this.setData({
          communityInfo: {
            id: id,  // 确保id正确
            name: data.name || "",
            address: data.address || "",
            building: data.building,   // 楼栋号
            unit: data.building,       // 单元号
            room: data.room,       // 门牌号
            propertyName: data.propertyName,   //物业名称
            propertyTel: data.propertyTel,   //物业电话
            longitude: data.longitude,   // 经度（地图用）
            latitude: data.latitude     // 纬度（地图用）
          }
        });
      })
      .catch((err) => {
        console.error("加载详情失败：", err);
        wx.showToast({ title: "加载失败", icon: "none" });
      })
      .finally(() => {
        wx.hideLoading();
      });
  },
  // 输入框内容变化处理
  onInputChange(e) {
    const { field } = e.currentTarget.dataset
    const value = e.detail.value
    this.setData({
      [`communityInfo.${field}`]: value
    })
  },

  /**
   * 修复版：获取当前位置（合并权限处理+定位+地址解析+标记创建）
   * 解决：方法重复、createMarker未定义、定位失败引导等问题
   */
  getCurrentLocation() {
    const that = this;
    // 避免重复触发定位
    if (that.data.isLocating) return;

    that.setData({
      isLocating: true,
      locationError: '' // 清空历史错误
    });

    // 步骤1：检查位置权限
    wx.getSetting({
      success: (settingRes) => {
        // 情况1：未授权位置权限，先请求授权
        if (!settingRes.authSetting['scope.userLocation']) {
          wx.authorize({
            scope: 'scope.userLocation',
            success: () => {
              // 授权成功后执行定位
              that.getWxLocation();
            },
            fail: () => {
              // 授权拒绝：引导用户手动开启
              that.setData({ isLocating: false });
              wx.showModal({
                title: '需要定位权限',
                content: '请在手机设置中开启本小程序的定位权限，否则无法获取当前位置',
                confirmText: '去设置',
                cancelText: '稍后',
                success: (res) => {
                  if (res.confirm) {
                    // 打开小程序权限设置页
                    wx.openSetting({
                      success: (res) => {
                        // 若用户在设置中开启了权限，重新定位
                        if (res.authSetting['scope.userLocation']) {
                          that.getCurrentLocation();
                        }
                      }
                    });
                  }
                }
              });
            }
          });
        } 
        // 情况2：已授权，直接执行定位
        else {
          that.getWxLocation();
        }
      },
      fail: () => {
        that.setData({
          isLocating: false,
          locationError: '权限检查失败，请重试'
        });
        wx.showToast({ title: '权限检查失败', icon: 'none' });
      }
    });
  },

  /**
   * 步骤2：调用微信原生定位API，获取经纬度
   */
  getWxLocation() {
    const that = this;
    wx.getLocation({
      type: 'gcj02', // 腾讯/微信地图默认坐标系（避免位置偏移）
      altitude: false, // 不需要海拔信息，优化性能
      success: (res) => {
        const { latitude, longitude } = res;
        // 步骤3：用微信地图选择器解析地址（自带逆地理编码，无需额外调用腾讯API）
        that.chooseWxLocation(latitude, longitude);
      },
      fail: (err) => {
        that.setData({ isLocating: false });
        // 细分定位失败原因，给出精准提示
        let errMsg = '定位失败，请重试';
        if (err.errCode === 12002) errMsg = '网络异常，无法获取位置';
        else if (err.errCode === 12003) errMsg = '定位超时，请稍后再试';
        else if (err.errMsg.includes('system permission denied')) errMsg = '系统拒绝定位权限';

        that.setData({ locationError: errMsg });
        wx.showToast({ title: errMsg, icon: 'none' });
      }
    });
  },

  /**
   * 步骤3：调用微信地图选择器，获取详细地址+创建地图标记
   */
  chooseWxLocation(latitude, longitude) {
    const that = this;
    wx.chooseLocation({
      latitude: latitude, // 初始定位纬度（避免地图跳转到默认位置）
      longitude: longitude, // 初始定位经度
      scale: 18, // 地图缩放级别（18级最精细）
      success: (locRes) => {
        console.log(locRes)
        console.log("小区模糊地址"+locRes.address)
        console.log("小区名称"+locRes.name)
        console.log("经度"+locRes.latitude)
        console.log("纬度"+locRes.longitude)
        // 解析返回的地址信息（微信已自带逆地理编码）
        const newCommunityInfo = {
          ...that.data.communityInfo,
          latitude: locRes.latitude,
          longitude: locRes.longitude,
          address: locRes.address, // 详细地址（如：XX街道XX号）
          name: locRes.name || '未知小区' // 小区/POI名称（优先用微信返回的名称）
        };
        // 创建地图标记点（修复：调用已定义的createMarker方法）
        const markers = that.createMarker(locRes.latitude, locRes.longitude);
        // 更新页面数据
        that.setData({
          communityInfo: newCommunityInfo,
          markers: markers
        });
        wx.showToast({ title: '位置获取成功', icon: 'success' });
      },
      fail: (err) => {
        // 排除"用户取消选择"的情况（无需提示错误）
        if (!err.errMsg.includes('cancel')) {
          wx.showToast({ title: '地址解析失败', icon: 'none' });
        }
      },
      complete: () => {
        // 无论成功/失败，关闭定位中状态
        that.setData({ isLocating: false });
      }
    });
  },

  /**
   * 新增：创建地图标记点方法（修复 that.createMarker 未定义问题）
   * @param {number} lat - 纬度
   * @param {number} lng - 经度
   * @returns {Array} 地图标记点数组
   */
  createMarker(lat, lng) {
    return [
      {
        id: 1, // 标记点唯一ID（多个标记时用于区分）
        latitude: lat,
        longitude: lng,
        title: '当前位置', // 点击标记时显示的标题
        width: 30, // 图标宽度（rpx）
        height: 30, // 图标高度（rpx）
        anchor: { x: 0.5, y: 0.5 } // 图标锚点（中心点对齐标记位置）
      }
    ];
  },

  // 手动选择位置（保留原功能，优化状态处理）
  chooseLocationManually() {
    const that = this;
    if (that.data.isLocating) return;

    that.setData({ isLocating: true });
    wx.chooseLocation({
      scale: 18,
      success: (res) => {
        const newCommunityInfo = {
          ...that.data.communityInfo,
          latitude: res.latitude,
          longitude: res.longitude,
          address: res.address,
          name: res.name || that.data.communityInfo.name
        };
        that.setData({
          communityInfo: newCommunityInfo,
          markers: that.createMarker(res.latitude, res.longitude)
        });
        wx.showToast({ title: '位置选择成功' });
      },
      fail: (err) => {
        if (!err.errMsg.includes('cancel')) {
          wx.showToast({ title: '选择位置失败', icon: 'none' });
        }
      },
      complete: () => {
        that.setData({ isLocating: false });
      }
    });
  },

  // 查看地图位置（保留原功能，优化参数校验）
  viewLocationOnMap() {
    const { latitude, longitude, name, address } = this.data.communityInfo;
    // 校验经纬度是否有效（避免打开空地图）
    if (!latitude || !longitude || latitude === 0 || longitude === 0) {
      wx.showToast({ title: '请先获取或选择位置', icon: 'none' });
      return;
    }

    wx.openLocation({
      latitude: Number(latitude),
      longitude: Number(longitude),
      name: name || '我的位置',
      address: address || '未知地址',
      scale: 18
    });
  },

  // 保存小区信息（保留原功能，优化表单验证）
  saveCommunityInfo() {
    const { name, building, room } = this.data.communityInfo;
    // 表单验证（trim() 去除空格，避免空输入）
    if (!name.trim()) {
      wx.showToast({ title: '请填写小区名称', icon: 'none' });
      return;
    }
    if (!building.trim()) {
      wx.showToast({ title: '请填写楼栋号', icon: 'none' });
      return;
    }
    if (!room.trim()) {
      wx.showToast({ title: '请填写门牌号', icon: 'none' });
      return;
    }

    this.setData({ isSaving: true });

    // 模拟接口请求（实际项目替换为wx.request）
    setTimeout(() => {
      // 保存到全局数据+本地存储（双重备份，避免数据丢失）
      app.globalData.communityInfo = this.data.communityInfo;
      wx.setStorageSync('communityInfo', this.data.communityInfo);

      this.setData({ isSaving: false });
      // 获取存储的用户手机号
      const userPhone = wx.getStorageSync('userPhone');
      
      // 获取存储的用户 token
      const userToken = wx.getStorageSync('userToken');
      console.log(this.data.communityInfo)
      post(API.insertCommunityInfo,this.data.communityInfo,{ formData: true })
      
      console.log(userToken)
      wx.showToast({ title: '保存成功', icon: 'success' });

      // 延迟返回上一页，让用户看到成功提示
      setTimeout(() => {
        wx.navigateBack({ delta: 1 }); // delta=1 表示返回上一级页面
      }, 1000);
    }, 800);
  }
})