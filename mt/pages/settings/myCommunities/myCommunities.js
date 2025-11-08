
// 1. 引入请求工具类
const { get, del, API } = require("../../../utils/request.js");
const app = getApp()

Page({
  data: {
    communities: [] // 所有房产列表
  },

  onLoad() {
    // 1. 接收从设置页传递的房产数据（若有）
    const eventChannel = this.getOpenerEventChannel();
    if (eventChannel) {
      eventChannel.on('acceptCommunitiesData', (data) => {
        this.setData({ communities: data.communities });
      });
    }
    // 2. 从本地存储加载数据（兜底：若未传递则读本地）
    this.getCommunityData()
  },
   // 页面每次显示时触发（包括从其他页面返回）
   onShow() {
    // 从编辑/新增页面返回时，重新加载数据
    // 加一层判断，避免刚进入页面时重复加载（onLoad已加载）
    if (this.data.communities.length > 0) {
      this.getCommunityData();
    }
  },
// 核心方法：调用接口并处理返回数据
getCommunityData() {
  // 显示加载中提示（提升用户体验）
  wx.showLoading({ title: "加载小区信息中..." });

  // 调用 get 请求：formData: true 表示按 form 格式传参（GET 请求会拼到 URL 上）
  get(API.getCommunityInfo, null, { formData: true })
    .then((resData) => {
      // 🔴 成功：resData 就是接口返回的业务数据（工具类已过滤 code/message）
      console.log("小区信息获取成功：", resData);
      
      // 1. （关键）将数据存入页面 data，用于 WXML 渲染
      this.setData({
        communities: resData
      });
    })
    .catch((err) => {
      // 🟡 失败：捕获业务错误（如接口返回 code≠200）或网络错误
      console.error("小区信息获取失败：", err);
      // 提示用户失败原因（工具类已自动提示，可自定义）
      wx.showToast({
        title: err.message || "获取失败，请重试",
        icon: "none",
        duration: 2000
      });
    })
    .finally(() => {
      // 🟢 无论成功/失败，都关闭加载提示
      wx.hideLoading();
    });
},
  /**
   * 跳转至「添加新房产」页
   */
  gotoAddCommunity() {
    wx.navigateTo({
      url: '/pages/settings/communityInfo/communityInfo?type=add'
    });
  },

  /**
   * 跳转至「编辑房产」页
   */
  gotoEditCommunity(e) {
     // 1. 获取当前点击项的小区 ID（从 data-id 中获取）
     const communityId = e.currentTarget.dataset.id;
     if (!communityId) {
       wx.showToast({ title: "未获取到小区ID", icon: "none" });
       return;
     }
     // 2. 携带 ID 跳转到编辑页面（使用 navigateTo 确保可返回）
     wx.navigateTo({
       // 编辑页面路径，通过 ?id=xxx 携带参数
       url: `/pages/settings/communityInfo/communityInfo?id=${communityId}`,
       success: () => {
         console.log("跳转至编辑页面，小区ID：", communityId);
       },
       fail: (err) => {
         console.error("跳转失败：", err);
         wx.showToast({ title: "跳转失败，请重试", icon: "none" });
       }
     });
  },

  /**
   * 显示删除确认弹窗
   */
  showDeleteConfirm(e) {
    const communityId = e.currentTarget.dataset.id;
    const communityName = this.data.communities.find(item => item.id === communityId)?.name || '';
    const that = this;

    wx.showModal({
      title: '确认删除',
      content: `确定要删除「${communityName}」的房产信息吗？删除后无法恢复。`,
      confirmText: '删除',
      cancelText: '取消',
      confirmColor: '#ff4d4f',
      success: (res) => {
        if (res.confirm) {
          that.deleteCommunity(communityId);
        }
      }
    });
  },

  /**
   * 执行删除房产逻辑
   */
  deleteCommunity(communityId) {
    const { communities } = this.data;
    const updatedCommunities = communities.filter(item => item.id !== communityId);
    get(`${API.deleteCommunityById}/${communityId}`).then((data) => {
      console.log(data)
    })
    this.setData({ communities: updatedCommunities });
    wx.setStorageSync('allCommunities', updatedCommunities);
    app.globalData.allCommunities = updatedCommunities;

    wx.showToast({ title: '删除成功', icon: 'success' });
  },

  /**
   * 查看房产详情
   */
  viewCommunityDetail(e) {
    const communityId = e.currentTarget.dataset.id;
    const targetCommunity = this.data.communities.find(item => item.id === communityId);
    if (!targetCommunity) return;

    wx.navigateTo({
      url: `/pages/communityDetail/communityDetail`,
      success: (res) => {
        res.eventChannel.emit('acceptCommunityDetail', {
          community: targetCommunity
        });
      }
    });
  }
})
