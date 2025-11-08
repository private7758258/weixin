Page({
  data: {
    isVip: 0,
    vipLevel: 0,
    vipExpireTime: null,
    isExpireSoon: false, // 是否即将到期（30天内）
    recordList: [] // 会员记录列表（模拟数据，实际从接口获取）
  },

  onLoad(options) {
    // 1. 获取会员状态（同权益页逻辑）
    this.getVipStatus(options);
    // 2. 获取会员记录列表
    this.getVipRecordList();
  },

  // 获取会员状态（从参数或缓存）
  getVipStatus(options) {
    let isVip = 0, vipLevel = 0, vipExpireTime = null;
    if (options.isVip !== undefined) {
      isVip = parseInt(options.isVip);
      vipLevel = parseInt(options.vipLevel);
      vipExpireTime = options.vipExpireTime;
    } else {
      const userVipInfo = wx.getStorageSync('userVipInfo');
      if (userVipInfo) {
        isVip = userVipInfo.isVip;
        vipLevel = userVipInfo.vipLevel;
        vipExpireTime = userVipInfo.vipExpireTime;
      }
    }

    // 判断是否即将到期（30天内）
    const isExpireSoon = this.checkExpireSoon(vipExpireTime);

    this.setData({
      isVip,
      vipLevel,
      vipExpireTime,
      isExpireSoon
    });
  },

  // 检查会员是否即将到期（30天内）
  checkExpireSoon(expireTime) {
    if (!expireTime) return false;
    const now = new Date().getTime();
    const expire = new Date(expireTime).getTime();
    const thirtyDays = 30 * 24 * 60 * 60 * 1000; // 30天毫秒数
    return (expire - now) <= thirtyDays;
  },

  // 获取会员记录列表（模拟接口请求）
  getVipRecordList() {
    // 实际项目中替换为后端接口请求（调用Java接口获取t_vip_order表数据）
    const mockRecordList = [
      {
        packageName: '年度黄金会员',
        amount: 169.00,
        createTime: '2024-01-15 14:30:22',
        status: 1 // 1=成功，0=失败
      },
      {
        packageName: '月度黄金会员',
        amount: 19.90,
        createTime: '2023-12-15 09:15:46',
        status: 1
      }
    ];

    this.setData({
      recordList: mockRecordList
    });
  },

  // 格式化时间（YYYY-MM-DD HH:MM 或 YYYY-MM-DD）
  formatTime(timeStr) {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hour = date.getHours().toString().padStart(2, '0');
    const minute = date.getMinutes().toString().padStart(2, '0');
    // 区分“日期时间”和“仅日期”（根据原始字符串长度）
    return timeStr.length > 10 ? 
      `${year}-${month}-${day} ${hour}:${minute}` : 
      `${year}-${month}-${day}`;
  },

  // 返回上一页
  navigateBack() {
    wx.navigateBack({ delta: 1 });
  },

  // 跳转到充值页
  navigateToVipRecharge() {
    wx.navigateTo({
      url: '/pages/settings/vipRecharge/vipRecharge'
    });
  }
});