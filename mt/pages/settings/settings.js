const { get, put, API } = require("../../utils/request.js");

Page({
  data: {       
    // 原有基础数据（全部保留，仅补充会员相关字段）
    subscribeTmplId: "0hQsZ0xjZMD35FVV46VVQhzHhmx3DRwzgF5DOLpUrcU", // 订阅消息模板ID
    openid: "o42mq7crmOxwt0u2kn0gRMw09wAo",  
    content:"触发告警测试",
    // api: {
    //   triggerAlarm: "http://localhost:9900/trigger-alarm" // 触发告警的 HTTP 接口
    // },
    userPhone: '',
    userAvatar: '../../static/1.jpeg',
    userName: '',
    userRole: '普通用户', 
    communityInfo: {      
      address: "",
      name: "",
      building: ""        
    },
    propertyInfo: {},
    contactCount: 0,
    deviceInfo: {
      count: 0,
      onlineCount: 0
    },
    noticeSetting: {
      id: "",
      soundAlarm: false,    
      subscribeLong: false,    
      subscribeAdd: 0,    
      subscribeOnce: false,    
      autoDial: false       
    },
    soundAlarm: false,    
    subscribeOnce: false,    
    subscribeLong: false,   
    subscribeAdd: 0,    
    autoDial: false,       
    userId: '', 
    // 会员核心字段（保留原有定义，新增 isExpireSoon 字段）
    isVip: 0, // 0=非会员，1=会员
    vipLevel: 0, // 0=非会员，1=黄金会员，2=钻石会员
    vipExpireTime: null, // 会员过期时间（修复重复定义问题，仅保留1个）
    isExpireSoon: false, // 新增：判断会员是否即将到期（30天内）
    // 移除内置充值页相关字段（改为跳转到独立页面，无需 pageType/currentVipType）
    
  },

  onLoad() {
    // 原有逻辑：先检查登录态，再查小区/设备信息 + 新增会员状态获取
    this.checkLoginStatus().then(() => {
      this.getCommunity(); 
      this.loadDeviceInfo();
      this.getUserVipStatus(); // 新增：加载会员状态
    });
    this.getNoticeSettings();
  },

  onShow() {
    // 原有逻辑 + 重新获取会员状态（避免缓存过期）
    this.checkLoginStatus().then(() => {
      this.getCommunity();
      this.getUserVipStatus(); // 新增：页面显示时刷新会员状态
    });
  },
  
  // ====================== 原有方法（全部保留，无修改）======================

  requestSubscribeMessage() {
    wx.requestSubscribeMessage({
      tmplIds: [this.data.subscribeTmplId],
      success: (res) => {
        console.log("订阅消息申请结果：", res);
        if (res[this.data.subscribeTmplId] === "accept") {
          this.data.noticeSetting = {
            ...this.data.noticeSetting, // 修复：保留原有字段，避免覆盖
            subscribeOnce: true
          }          
          this.updateNoticeSetting();
          this.getNoticeSettings();
          wx.showToast({ title: "订阅消息成功", icon: "success" });
        } else if (res[this.data.subscribeTmplId] === "reject") {
          wx.showToast({ title: "已拒绝订阅消息", icon: "none" });
        } else if (res[this.data.subscribeTmplId] === "ban") {
          wx.showToast({ title: "已永久拒绝订阅消息", icon: "none" });
        }
      },
      fail: (err) => {
        console.error("订阅消息申请失败：", err);
        wx.showToast({ title: "订阅消息申请出错", icon: "none" });
      }
    });
  },

  getNoticeSettings: function() {
    wx.showLoading({ title: '加载中...', mask: true });
    get(API.getNoticeConfig)
      .then((resData) => {
        wx.hideLoading();
        console.log(this.data.noticeSetting)
        this.setData({
          noticeSetting: {
            id: resData.id,
            soundAlarm: resData.soundAlarm || false,
            subscribeOnce: resData.subscribeOnce || false,
            subscribeLong: resData.subscribeLong || false,
            subscribeAdd: resData.subscribeAdd || 0,
            autoDial: resData.autoDial || false
          }
        });
      })
      .catch((err) => {
        wx.hideLoading();
        console.error('获取通知设置失败:', err);
        wx.showToast({ title: '网络异常', icon: 'none', duration: 2000 });
      });
  },

  updateNoticeSetting: function() {
    wx.showLoading({ title: '保存中...', mask: true });
    put(API.updateNoticeConfig, this.data.noticeSetting)
      .then((resData) => {
        wx.hideLoading();
        if (resData && resData.code !== 0) {
          wx.showToast({ title: resData.msg || '保存失败', icon: 'none', duration: 2000 });
          this.getNoticeSettings();
        } else {
          wx.showToast({ title: '保存成功', icon: 'success', duration: 1500 });
        }
      })
      .catch((err) => {
        wx.hideLoading();
        console.error('更新通知设置失败:', err);
        wx.showToast({ title: '网络异常', icon: 'none', duration: 2000 });
        this.getNoticeSettings();
      });
  },

  checkLoginStatus() {
    return new Promise((resolve) => {
      const userPhone = wx.getStorageSync('userPhone');
      const userToken = wx.getStorageSync('userToken');
      const userId = wx.getStorageSync('userId');
      this.setData({
        userPhone,
        userId,
        userAvatar: this.data.userAvatar || 'https://picsum.photos/seed/default/100/100'
      });
      resolve();
    });
  },

  getCommunity() {
    const { userId } = this.data;
    wx.showLoading({ title: "加载小区信息..." });
    get(API.getCommunityByOne) 
      .then((resData) => {
        const finalCommunityInfo = {
          name: resData.name || "",
          address: resData.address || "",
          building: resData.building || ""
        };
        this.setData({ communityInfo: finalCommunityInfo });
      })
      .catch((err) => {
        console.error("小区信息获取失败：", err);
        this.setData({ communityInfo: { name: "", address: "", building: "" } });
        wx.showToast({ title: err.message || "获取小区信息失败", icon: "none", duration: 2000 });
      })
      .finally(() => {
        wx.hideLoading();
      });
  },

  handlePhoneLogin(e) {
    const that = this;
    if (!e.detail.code) {
      wx.showToast({ title: '请允许获取手机号以完成登录', icon: 'none' });
      return;
    }
  
    wx.showLoading({ title: '登录中...' });
    wx.login({
      success: (loginRes) => {
        if (loginRes.code) {
          wx.request({
            url: 'http://localhost:9900/wx/login',
            method: 'POST',
            data: {
              wxLoginCode: loginRes.code,
              phoneCode: e.detail.code    
            },
            success: (res) => {
              wx.hideLoading();
              if (res.data.success && res.data.code === 200) {
                const loginData = res.data.data; 
                // 原有存储逻辑 + 新增会员信息存储
                wx.setStorageSync('userPhone', loginData.phone);
                wx.setStorageSync('isVip', loginData.userInfo.isVip);
                wx.setStorageSync('vipLevel', loginData.userInfo.vipLevel);
                wx.setStorageSync('vipExpireTime', loginData.userInfo.vipExpireTime);
                wx.setStorageSync('userToken', loginData.token);
                wx.setStorageSync('userId', loginData.userId);
                wx.setStorageSync('openid', loginData.openid);
                wx.setStorageSync('userVipInfo', { // 新增：统一存储会员信息到缓存
                  isVip: loginData.userInfo.isVip,
                  vipLevel: loginData.userInfo.vipLevel,
                  vipExpireTime: loginData.userInfo.vipExpireTime
                });
                
                // 原有页面更新 + 新增会员字段更新
                that.setData({
                  userPhone: loginData.phone,
                  userId: loginData.userId,
                  openid: loginData.openid,
                  // 新增：更新会员状态到页面
                  isVip: loginData.userInfo.isVip,
                  vipLevel: loginData.userInfo.vipLevel,
                  vipExpireTime: loginData.userInfo.vipExpireTime,
                  isExpireSoon: that.checkExpireSoon(loginData.userInfo.vipExpireTime)
                });
                
                that.getCommunity();
                wx.showToast({ title: '登录成功', icon: 'success' });
              } else {
                wx.showToast({ title: '登录失败，请重试', icon: 'none' });
                console.error("登录失败，后端返回：", res.data);
              }
            },
            fail: (err) => {
              wx.hideLoading();
              wx.showToast({ title: '网络错误，登录失败', icon: 'none' });
              console.error("登录请求失败：", err);
            }
          });
        } else {
          wx.hideLoading();
          wx.showToast({ title: '获取微信登录凭证失败', icon: 'none' });
        }
      },
      fail: (err) => {
        wx.hideLoading();
        wx.showToast({ title: '微信登录授权失败', icon: 'none' });
        console.error("wx.login 调用失败：", err);
      }
    });
  },

  maskPhone(phone) {
    if (!phone) return '';
    return phone.slice(0, 3) + '****' + phone.slice(7);
  },

  confirmLogout() {
    wx.showModal({
      title: '退出登录',
      content: '确定要退出当前登录吗？',
      confirmColor: '#ff4d4f',
      success: (res) => {
        if (res.confirm) {
          // 原有缓存清空 + 新增会员缓存清空
          wx.clearStorageSync('userPhone');
          wx.clearStorageSync('userToken');
          wx.clearStorageSync('userId');
          wx.clearStorageSync('isVip');
          wx.clearStorageSync('vipLevel');
          wx.clearStorageSync('vipExpireTime');
          wx.clearStorageSync('userVipInfo'); // 新增：清空会员信息缓存
          
          // 原有页面重置 + 新增会员字段重置
          this.setData({
            userPhone: '',
            userId: '',
            communityInfo: { name: '', address: '', building: '' },
            isVip: 0,
            vipLevel: 0,
            vipExpireTime: null,
            isExpireSoon: false
          });
          
          wx.reLaunch({ url: '/pages/index/index' });
        }
      }
    });
  },

  loadDeviceInfo() {
    wx.getStorage({
      key: 'deviceInfo',
      success: (res) => {
        this.setData({ deviceInfo: res.data });
      },
      fail: () => {
        this.setData({ deviceInfo: { count: 0, onlineCount: 0 } });
      }
    });
  },

  navigateToDeviceBinding() {
    wx.navigateTo({ url: '/pages/settings/deviceBinding/deviceBinding' });
  },

  handleImageError(e) {
    if (!e.currentTarget.dataset.errImgSet) {
      this.setData({ userAvatar: 'https://picsum.photos/seed/default/100/100' });
      e.currentTarget.dataset.errImgSet = true;
    }
  },

  navigateToProfile() {
    wx.navigateTo({ url: '/pages/profile/profile' });
  },

  navigateToCommunityInfo() {
    wx.navigateTo({ url: '/pages/settings/myCommunities/myCommunities' });
  },

  navigateToPropertyBinding() {
    wx.navigateTo({ url: '/pages/propertyBinding/propertyBinding' });
  },

  navigateToContacts() {
    wx.navigateTo({ url: '/pages/settings/contacts/contacts' });
  },

  navigateToContactSettings() {
    wx.navigateTo({ url: '/pages/settings/contactSettings/contactSettings' });
  },

  onSoundAlarmChange(e) {
    this.setData({ soundAlarm: e.detail.value });
    const noticeSetting = { ...this.data.noticeSetting };
    noticeSetting.soundAlarm = e.detail.value;
    this.setData({ noticeSetting });
    this.updateNoticeSetting();
  },
  onLongChange(e) {
    this.setData({ vibrationReminder: e.detail.value });
    wx.setStorageSync('vibrationReminder', e.detail.value);
    const noticeSetting = { ...this.data.noticeSetting };
    noticeSetting.subscribeLong = e.detail.value;
    this.setData({ noticeSetting });
    this.updateNoticeSetting();
  },
  onVibrationChange(e) {
    this.setData({ vibrationReminder: e.detail.value });
    wx.setStorageSync('vibrationReminder', e.detail.value);
    const noticeSetting = { ...this.data.noticeSetting };
    noticeSetting.subscribeOnce = e.detail.value;
    this.setData({ noticeSetting });
    this.updateNoticeSetting();
  },

  onAutoDialChange(e) {
    this.setData({ autoDial: e.detail.value });
    wx.setStorageSync('autoDial', e.detail.value);
    const noticeSetting = { ...this.data.noticeSetting };
    noticeSetting.autoDial = e.detail.value;
    this.setData({ noticeSetting });
    this.updateNoticeSetting();
  },

  clearHistory() {
    wx.showModal({
      title: '确认清空',
      content: '确定要删除所有告警历史数据吗？此操作不可恢复。',
      confirmColor: '#ff4d4f',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync('alarmHistory');
          wx.showToast({ title: '历史记录已清空', icon: 'success' });
        }
      }
    });
  },

  navigateToSuggestionBox() {
    wx.navigateTo({ url: '/pages/settings/suggestionBox/suggestionBox' });
  },

  navigateToHelp() {
    wx.navigateTo({ url: '/pages/help/index' });
  },

  navigateToAbout() {
    wx.navigateTo({ url: '/pages/settings/aboutUs/aboutUs' });
  },

  // ====================== 新增/修改的会员相关方法 ======================
  /**
   * 1. 格式化会员过期时间（YYYY-MM-DD）
   */
  formatTime(date) {
    if (!date) return '';
    const d = new Date(date);
    return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
  },

  /**
   * 2. 判断会员是否即将到期（30天内）
   */
  checkExpireSoon(expireTime) {
    if (!expireTime) return false;
    const now = new Date().getTime();
    const expire = new Date(expireTime).getTime();
    const thirtyDays = 30 * 24 * 60 * 60 * 1000; // 30天毫秒数
    return (expire - now) <= thirtyDays;
  },

  /**
   * 3. 获取用户会员状态（从后端接口+缓存）
   */
  getUserVipStatus() {
    const { userId } = this.data;
    if (!userId) return; // 无用户ID时不请求

    // 调用后端会员状态接口（需在 API 对象中配置 getVipStatus 地址）
    get(API.getVipStatus+"/"+userId) 
      .then((resData) => {
        if (resData.code === 200) {
          const { isVip, vipLevel, vipExpireTime } = resData.data;
          const isExpireSoon = this.checkExpireSoon(vipExpireTime);

          // 更新页面会员状态
          this.setData({
            isVip,
            vipLevel,
            vipExpireTime,
            isExpireSoon
          });
          // 同步会员信息到缓存（供其他页面使用）
          wx.setStorageSync('userVipInfo', {
            isVip,
            vipLevel,
            vipExpireTime
          });
        }
      })
      .catch((err) => {
        console.error('获取会员状态失败:', err);
        // 接口失败时从缓存读取，避免页面空白
        const userVipInfo = wx.getStorageSync('userVipInfo');
        if (userVipInfo) {
          this.setData({
            isVip: userVipInfo.isVip,
            vipLevel: userVipInfo.vipLevel,
            vipExpireTime: userVipInfo.vipExpireTime,
            isExpireSoon: this.checkExpireSoon(userVipInfo.vipExpireTime)
          });
        }
      });
  },

  /**
   * 4. 跳转到会员充值页（独立页面，传递会员参数）
   */
  navigateToVipRecharge() {
    const { isVip, vipLevel, vipExpireTime } = this.data;
    wx.navigateTo({
      url: `/pages/settings/vipRecharge/vipRecharge?isVip=${isVip}&vipLevel=${vipLevel}&vipExpireTime=${vipExpireTime}`
    });
  },

  /**
   * 5. 跳转到会员权益页（传递会员参数）
   */
  navigateToVipBenefits() {
    const { isVip, vipLevel, vipExpireTime } = this.data;
    wx.navigateTo({
      url: `/pages/settings/vipBenefits/vipBenefits?isVip=${isVip}&vipLevel=${vipLevel}&vipExpireTime=${vipExpireTime}`
    });
  },

  /**
   * 6. 跳转到会员记录页（仅会员可见，传递会员参数）
   */
  navigateToVipRecord() {
    const { isVip, vipLevel, vipExpireTime } = this.data;
    wx.navigateTo({
      url: `/pages/settings/vipRecord/vipRecord?isVip=${isVip}&vipLevel=${vipLevel}&vipExpireTime=${vipExpireTime}`
    });
  },

  /**
   * 7. 购买会员成功后更新状态（对接支付回调）
   * @param {number} level - 会员等级（1=黄金，2=钻石）
   * @param {number} duration - 有效期（天）
   */
  updateVipStatus(level, duration) {
    const now = new Date();
    const expireTime = new Date(now.getTime() + duration * 24 * 60 * 60 * 1000);
    const { userId } = this.data;

    // 1. 更新页面状态
    this.setData({
      isVip: 1,
      vipLevel: level,
      vipExpireTime: expireTime,
      isExpireSoon: false
    });

    // 2. 同步到后端（需在 API 对象中配置 updateVipStatus 地址）
    put(API.updateVipStatus, {
      userId,
      vipLevel: level,
      expireTime: expireTime,
      isVip: 1
    })
    .then((resData) => {
      if (resData.code === 200) {
        // 3. 同步到缓存
        wx.setStorageSync('userVipInfo', {
          isVip: 1,
          vipLevel: level,
          vipExpireTime: expireTime
        });
        wx.setStorageSync('isVip', 1);
        wx.setStorageSync('vipLevel', level);
        wx.setStorageSync('vipExpireTime', expireTime);
        wx.showToast({ title: '会员开通成功', icon: 'success' });
      }
    })
    .catch((err) => {
      console.error('更新会员状态失败:', err);
      wx.showToast({ title: '会员开通成功，但状态同步失败', icon: 'none' });
    });
  },
  //跳转会员充值
  navigateToVipAccount(){
    wx.navigateTo({
      url: `/pages/settings/vipAccount/vipAccount`
    });
  }
});