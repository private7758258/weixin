Page({
  /**
   * 页面的初始数据
   */
  data: {
    // 控制弹窗显示与隐藏
    showContactModal: false,
    // 联系信息（可复制内容）
    contactInfo: 'vvprivate'
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {

  },

  /**
   * 联系对接按钮点击事件
   */
  toInvestorContact() {
    this.setData({
      showContactModal: true
    });
  },

  /**
   * 加入我们按钮点击事件
   */
  toDeveloperJoin() {
    this.setData({
      showContactModal: true
    });
  },

  /**
   * 提交建议按钮点击事件 - 跳转到建议箱页面
   */
  toSuggestForm() {
    wx.navigateTo({
      url: '/pages/settings/suggestionBox/suggestionBox',
      fail: (err) => {
        console.error('跳转失败:', err);
        wx.showToast({
          title: '页面不存在',
          icon: 'none',
          duration: 2000
        });
      }
    });
  },

  /**
   * 关闭弹窗
   */
  closeModal() {
    this.setData({
      showContactModal: false
    });
  },

  /**
   * 复制联系信息
   */
  copyContactInfo() {
    const that = this;
    wx.setClipboardData({
      data: that.data.contactInfo,
      success(res) {
        // 复制成功提示
        wx.showToast({
          title: '复制成功',
          icon: 'success',
          duration: 2000
        });
        // 关闭弹窗
        that.closeModal();
      },
      fail(err) {
        console.error('复制失败:', err);
        wx.showToast({
          title: '复制失败',
          icon: 'none',
          duration: 2000
        });
      }
    });
  }
})
