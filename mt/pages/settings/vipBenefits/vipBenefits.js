Page({
  data: {
    // 从上级页面传递的会员字段（或从缓存/接口获取）
    isVip: 0,
    vipLevel: 0,
    vipExpireTime: null
  },

  onLoad(options) {
    // 1. 优先从上级页面参数获取会员状态（若通过navigateTo传递）
    if (options.isVip !== undefined) {
      this.setData({
        isVip: parseInt(options.isVip),
        vipLevel: parseInt(options.vipLevel),
        vipExpireTime: options.vipExpireTime
      });
    } else {
      // 2. 从本地缓存获取（避免参数丢失）
      const userVipInfo = wx.getStorageSync('userVipInfo');
      if (userVipInfo) {
        this.setData({
          isVip: userVipInfo.isVip,
          vipLevel: userVipInfo.vipLevel,
          vipExpireTime: userVipInfo.vipExpireTime
        });
      }
    }
  },

  // 返回上一页（权益页 → 设置页）
  navigateBack() {
    wx.navigateBack({
      delta: 1 // 返回上一级页面
    });
  },

  // 跳转到会员充值页（开通/升级会员）
  navigateToVipRecharge() {
    wx.navigateTo({
      url: '/pages/settings/vipRecharge/vipRecharge' // 与之前定义的充值页路径一致
    });
  }
});