const app = getApp()
// 引入CryptoJS（用于MD5加密，需先在utils文件夹放入crypto-js.min.js）
const CryptoJS = require('../../utils/crypto-js.min.js')

// 腾讯地图签名生成函数（核心：按ASCII排序+MD5加密）
function generateTencentMapSign(params, key, sk) {
  // 1. 基础参数：必须包含key、timestamp、nonce_str
  const baseParams = {
    key: key,
    timestamp: Math.floor(Date.now() / 1000), // 秒级时间戳（10位）
    nonce_str: Math.random().toString(36).substr(2, 10) // 10位随机字符串
  }

  // 2. 合并所有参数（用户参数+基础参数）
  const allParams = { ...params, ...baseParams }

  // 3. 参数按ASCII码从小到大排序（腾讯强制要求）
  const sortedKeys = Object.keys(allParams).sort()
  let signStr = ''
  sortedKeys.forEach(k => {
    signStr += `${k}=${allParams[k]}&` // 拼接格式：key=value&
  })

  // 4. 末尾拼接SK，生成签名原串
  signStr += `sk=${sk}`

  // 5. MD5加密+转大写（生成最终sign）
  const sign = CryptoJS.MD5(signStr).toString().toUpperCase()

  // 6. 移除最终请求中的明文key（签名已包含，请求中传key会报301）
  const { key: _, ...finalParams } = allParams
  finalParams.sign = sign // 加入生成的sign

  return finalParams
}
Page({
  data: {
    searchKeyword: '',       // 搜索关键词
    isSearching: false,      // 搜索中状态
    isLocating: false,       // 定位中状态
    isSaving: false,         // 保存中状态
    searchResult: [],        // 搜索结果
    propertyInfo: {          // 表单数据
      name: '',
      phone: '',
      address: '',
      workTime: ''
    },
    isLocating: false, // 定位加载状态
    isSearching: false, // 搜索加载状态
    // 腾讯地图配置（直接填入你的Key和SK，无需修改）
    tencentMapConfig: {
      key: '35CBZ-7W6R3-5EW3C-OI2IZ-PZ4JK-NIBJQ',
      sk: 'ki6ojNTXyKYRyYhASN4KktZxOEyPmCZy'
    },
    // 新增：热门物业测试数据
    hotProperties: [
      {
        id: 1,
        name: "阳光花园物业服务中心",
        address: "北京市朝阳区阳光花园1号楼1层",
        phone: "010-12345678",
        workTime: "08:00-20:00"
      },
      {
        id: 2,
        name: "山水家园物业办公室",
        address: "上海市浦东新区山水家园3号楼底商",
        phone: "021-87654321",
        workTime: "07:30-19:30"
      },
      {
        id: 3,
        name: "幸福里物业服务部",
        address: "广州市天河区幸福里小区东门物业楼",
        phone: "020-98765432",
        workTime: "08:30-21:00"
      }
    ]
  },

  // 搜索输入框变化
  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value.trim() })
  },

  // 清空搜索关键词
  clearSearch() {
    this.setData({ searchKeyword: '', searchResult: [] })
  },

  // 搜索物业（模拟接口请求）
  searchProperty() {
    const { searchKeyword } = this.data
    if (!searchKeyword) {
      wx.showToast({ title: '请输入搜索关键词', icon: 'none' })
      return
    }

    this.setData({ isSearching: true })

    // 模拟接口延迟（实际项目替换为wx.request）
    setTimeout(() => {
      // 从热门物业中筛选匹配结果（模拟搜索逻辑）
      const matchedResult = this.data.hotProperties.filter(item => 
        item.name.includes(searchKeyword) || item.address.includes(searchKeyword)
      )

      this.setData({
        searchResult: matchedResult,
        isSearching: false
      })
    }, 800)
  },

  // 1. 点击“附近物业”按钮：先获取位置权限+定位
  getLocation() {
    const that = this
    that.setData({ isLocating: true })

    // 第一步：检查位置权限
    wx.getSetting({
      success: (settingRes) => {
        // 未授权：引导用户授权
        if (!settingRes.authSetting['scope.userLocation']) {
          wx.authorize({
            scope: 'scope.userLocation',
            success: () => that.getWxLocation(), // 授权成功→获取定位
            fail: () => {
              that.setData({ isLocating: false })
              // 授权拒绝：引导用户去设置页开启
              wx.showModal({
                title: '需要位置权限',
                content: '请开启位置权限，才能查询附近物业',
                confirmText: '去设置',
                success: (res) => {
                  if (res.confirm) wx.openSetting()
                }
              })
            }
          })
        } 
        // 已授权：直接获取定位
        else {
          that.getWxLocation()
        }
      },
      fail: () => {
        that.setData({ isLocating: false })
        wx.showToast({ title: '权限检查失败', icon: 'none' })
      }
    })
  },

  // 2. 调用微信原生定位API，获取经纬度
  getWxLocation() {
    const that = this
    wx.getLocation({
      type: 'gcj02', // 腾讯地图必须用gcj02坐标系（避免位置偏移）
      altitude: false,
      success: (res) => {
        const { latitude, longitude } = res
        // 定位成功→查询附近物业（传入经纬度）
        that.searchNearbyProperty(latitude, longitude)
      },
      fail: (err) => {
        that.setData({ isLocating: false })
        let errMsg = '定位失败'
        if (err.errCode === 12002) errMsg = '网络异常，无法定位'
        else if (err.errCode === 12003) errMsg = '定位超时'
        wx.showToast({ title: errMsg, icon: 'none' })
      }
    })
  },

  // 3. 核心：调用腾讯地图POI接口，查询附近物业
  searchNearbyProperty(lat, lng) {
    const that = this
    const { key, sk } = that.data.tencentMapConfig
    that.setData({ isSearching: true, searchKeyword: '附近物业' })

    // ① 构造POI搜索参数（查询“物业”，半径2000米）
    const poiParams = {
      keyword: '物业', // 搜索关键词
      location: `${lat},${lng}`, // 定位经纬度（中心点）
      radius: 2000, // 搜索半径（2000米，可调整）
      page_size: 10, // 最多返回10条结果
      page_index: 0, // 第1页
      output: 'json'
    }

    // ② 生成签名参数（关键：避免111签名错误）
    const signedParams = generateTencentMapSign(poiParams, key, sk)

    // ③ 调用腾讯地图POI搜索接口
    wx.request({
      url: 'https://apis.map.qq.com/ws/place/v1/search', // 腾讯POI接口地址
      method: 'GET',
      data: signedParams, // 传入带签名的参数（无明文key）
      success: (res) => {
        const { status, data, message } = res.data
        if (status === 0) {
          // 接口成功：处理物业数据（提取名称、电话、地址）
          const propertyList = data.map(item => ({
            id: item.id,
            name: item.title, // 物业名称
            phone: item.tel || '未提供', // 物业电话（无则显示“未提供”）
            address: item.address, // 物业地址
            workTime: '未标注' // 腾讯POI不返回工作时间，默认显示
          }))
          that.setData({ searchResult: propertyList })
          wx.showToast({ title: `找到${propertyList.length}个物业`, icon: 'none' })
        } else {
          // 接口失败：显示错误信息
          console.error('腾讯地图接口错误：', message)
          wx.showToast({ title: `查询失败：${message}`, icon: 'none' })
        }
      },
      fail: (err) => {
        console.error('请求失败：', err)
        wx.showToast({ title: '网络错误，请重试', icon: 'none' })
      },
      complete: () => {
        that.setData({ isSearching: false, isLocating: false })
      }
    })
  },
  // 选择物业（填充到表单）
  selectProperty(e) {
    const selectedItem = e.currentTarget.dataset.item
    this.setData({
      propertyInfo: {
        name: selectedItem.name,
        phone: selectedItem.phone || '',
        address: selectedItem.address,
        workTime: selectedItem.workTime || ''
      },
      searchResult: [] // 选择后清空结果
    })
  },

  // 表单-物业名称变化
  onNameChange(e) {
    this.setData({ 'propertyInfo.name': e.detail.value.trim() })
  },

  // 表单-电话变化
  onPhoneChange(e) {
    // 过滤非数字字符（仅保留数字和+）
    const phone = e.detail.value.replace(/[^0-9+]/g, '')
    this.setData({ 'propertyInfo.phone': phone })
  },

  // 表单-地址变化
  onAddressChange(e) {
    this.setData({ 'propertyInfo.address': e.detail.value.trim() })
  },

  // 表单-工作时间变化
  onWorkTimeChange(e) {
    this.setData({ 'propertyInfo.workTime': e.detail.value.trim() })
  },

  // 保存物业信息
  savePropertyInfo() {
    const { name, phone, address, workTime } = this.data.propertyInfo
    // 二次校验（防止禁用按钮失效）
    if (!name || !phone) {
      wx.showToast({ title: '请填写物业名称和电话', icon: 'none' })
      return
    }

    this.setData({ isSaving: true })

    // 模拟保存到服务器/本地存储
    setTimeout(() => {
      // 1. 保存到本地存储（关联当前小区）
      const currentCommunity = app.globalData.currentCommunity || {}
      const propertyData = {
        id: Date.now(),
        communityId: currentCommunity.id || 'temp',
        ...this.data.propertyInfo,
        createTime: new Date().toLocaleString()
      }

      // 2. 存储到本地（实际项目可存服务器）
      const savedProperties = wx.getStorageSync('savedProperties') || []
      savedProperties.push(propertyData)
      wx.setStorageSync('savedProperties', savedProperties)

      // 3. 提示+返回上一页
      this.setData({ isSaving: false })
      wx.showToast({ title: '物业信息绑定成功', icon: 'success' })

      setTimeout(() => {
        wx.navigateBack({ delta: 1 })
      }, 1200)
    }, 1000)
  }
})