const { get, put, API } = require("../../../utils/request.js");

Page({
  data: {
    // 当前选中的标签页（gold/diamond）
    activeTab: 'gold',
    // 当前选中的套餐ID
    selectedPackageId: null,
    // 套餐标签（如"最受欢迎"、"性价比高"等）
    packageTags: {
      3: '最受欢迎',  // 年度黄金会员
      6: '性价比高'   // 年度钻石会员
    },
    // 所有套餐数据
    allPackages: [],
    // 分类后的套餐数据
    packages: {
      gold: [],    // 黄金会员套餐
      diamond: []  // 钻石会员套餐
    },
    // 用户信息
    userInfo: {
      isVip: false,
      vipLevel: 1, // 1-黄金 2-钻石
      vipExpireTime: ''
    }
  },

  onLoad() {
    // 获取套餐数据
    this.getVipPackages();
    // 获取用户信息
    this.getUserInfo();
  },

  // 从接口获取会员套餐数据
  getVipPackages() {
    get(API.getVipPackage)
      .then((resData) => {
        console.log('会员套餐数据:', resData);
        
        // 处理接口返回的数据
        const packages = this.processPackageData(resData);
        
        this.setData({
          allPackages: packages,
          packages: {
            gold: packages.filter(item => item.level === 1),
            diamond: packages.filter(item => item.level === 2)
          },
          // 默认选中黄金会员的第一个套餐
          selectedPackageId: packages.filter(item => item.level === 1)[0]?.packageId || null
        });
      })
      .catch((err) => {
        console.error('获取套餐数据失败:', err);
        wx.showToast({
          title: '获取套餐失败',
          icon: 'none'
        });
      });
  },

  // 处理套餐数据，提取时长信息
  processPackageData(rawData) {
    // 将对象转换为数组（如果后端返回的是对象而非数组）
    const packages = Array.isArray(rawData) ? rawData : Object.values(rawData);
    
    return packages.map(pkg => {
      // 从套餐名称中提取时长信息
      let duration = 1;
      let unit = '月';
      
      if (pkg.packageName.includes('季度')) {
        duration = 3;
        unit = '月';
      } else if (pkg.packageName.includes('年度')) {
        duration = 12;
        unit = '月';
      }
      
      return {
        ...pkg,
        duration,
        unit
      };
    });
  },

  // 获取用户信息
  getUserInfo() {
    // 模拟从接口获取用户信息
    const userInfo = wx.getStorageSync('userInfo') || {
      isVip: false,
      vipLevel: 1,
      vipExpireTime: ''
    };
    this.setData({ userInfo });
  },

  // 切换标签页
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab;
    const packages = this.data.packages;
    
    this.setData({ 
      activeTab: tab,
      // 切换标签时默认选中对应标签的第一个套餐
      selectedPackageId: tab === 'gold' 
        ? packages.gold[0]?.packageId || null
        : packages.diamond[0]?.packageId || null
    });
  },

  // 选择套餐
  selectPackage(e) {
    const packageId = e.currentTarget.dataset.packageid;
    this.setData({ selectedPackageId: packageId });
  },
/**
   * 【新增】格式化新的会员有效期（用于应付金额区域提示）
   * @returns {string} 格式化后的日期（YYYY-MM-DD）
   */
  formatNewExpireTime() {
    const { selectedPackageInfo, userInfo } = this.data;
    // 校验数据完整性
    if (!selectedPackageInfo || !selectedPackageInfo.duration) return '';

    // 计算新有效期（复用原有计算逻辑）
    const newExpireTime = this.calculateExpireTime(
      userInfo.vipExpireTime,
      selectedPackageInfo.duration,
      selectedPackageInfo.unit || '月'
    );

    // 格式化日期（复用原有格式化方法）
    return this.formatTime(newExpireTime);
  },
  // 确认购买
  confirmPurchase() {
    const { selectedPackageId, selectedPackageInfo } = this.data;
   // 1. 校验套餐选中状态
   if (!selectedPackageId || !selectedPackageInfo) {
    wx.showToast({ title: '请选择有效的会员套餐', icon: 'none' });
    return;
  }
  // 2. 校验价格有效性（防止0元或负数价格）
  const validPrice = selectedPackageInfo.price > 0 && !isNaN(selectedPackageInfo.price);
  if (!validPrice) {
    wx.showToast({ title: '套餐价格异常，请重试', icon: 'none' });
    console.error('无效套餐价格:', selectedPackageInfo.price);
    return;
  }
  
    
    // 模拟发起支付请求
    wx.showLoading({ title: '处理中...' });
    
    // 实际项目中这里应该调用支付接口
    setTimeout(() => {
      wx.hideLoading();
      
      // 模拟支付成功
      wx.showToast({
        title: `${this.data.userInfo.isVip ? '续费' : '开通'}成功`,
        icon: 'success',
        duration: 2000
      });
      
      // 计算新的会员到期时间并更新
      const newExpireTime = this.calculateNewExpireTime(
        this.data.userInfo.vipExpireTime, 
        selectedInfo.duration,
        selectedInfo.unit
      );
      
      // 更新用户信息
      const updatedUserInfo = {
        ...this.data.userInfo,
        isVip: true,
        vipLevel: selectedInfo.level,
        vipExpireTime: newExpireTime
      };
      
      // 保存到本地存储
      wx.setStorageSync('userInfo', updatedUserInfo);
      
      // 返回上一页
      setTimeout(() => {
        wx.navigateBack();
      }, 2000);
    }, 1500);
  },

  // 计算新的会员到期时间
  calculateNewExpireTime(currentExpireTime, duration, unit) {
    let expireDate;
    
    // 如果当前不是会员或会员已过期，从当前时间开始计算
    if (!currentExpireTime || new Date(currentExpireTime) <= new Date()) {
      expireDate = new Date();
    } else {
      expireDate = new Date(currentExpireTime);
    }
    
    // 根据时长和单位计算新的到期时间
    if (unit === '月') {
      expireDate.setMonth(expireDate.getMonth() + duration);
    } else if (unit === '年') {
      expireDate.setFullYear(expireDate.getFullYear() + duration);
    }
    
    return expireDate.toISOString();
  },

  // 格式化时间
  formatTime(timeStr) {
    if (!timeStr) return '';
    
    const date = new Date(timeStr);
    return `${date.getFullYear()}-${this.padZero(date.getMonth() + 1)}-${this.padZero(date.getDate())}`;
  },

  // 补零函数
  padZero(num) {
    return num < 10 ? `0${num}` : num;
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack();
  },

  // 获取当前选中的套餐信息
  get selectedPackageInfo() {
    const selected = this.data.allPackages.find(
      item => item.packageId === this.data.selectedPackageId
    );
    // 数据校验：确保价格为有效数字
    if (!selected) return null;
    return {
      ...selected,
      price: typeof selected.price === 'number' ? selected.price : parseFloat(selected.price) || 0
    };
  },
  
});
    