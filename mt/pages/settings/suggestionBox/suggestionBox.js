const app = getApp()
const { post, API } = require("../../../utils/request.js");
Page({
  data: {
    opinionText: '',      // 意见内容
    tell: '',         // 联系方式
    isSubmitting: false  // 是否正在提交
  },

  // 监听页面加载
  onLoad() {
    // 可以在这里添加页面初始化逻辑
  },

  // 意见内容变化时触发
  onSuggestionChange(e) {
    this.setData({
      opinionText: e.detail.value
    })
  },

  // 联系方式变化时触发
  onContactChange(e) {
    this.setData({
      tell: e.detail.value
    })
  },

  // 提交意见反馈
  submitSuggestion() {
    // 验证内容是否为空
    if (!this.data.opinionText.trim()) {
      wx.showToast({
        title: '请输入您的意见或建议',
        icon: 'none',
        duration: 2000
      })
      return
    }
     // 验证电话号码（如果填写）
    if (this.data.tell && this.data.tell.trim()) {
      const tellTrimmed = this.data.tell.trim();
      // 移除所有非数字字符，只保留数字
      const phoneNumber = tellTrimmed.replace(/\D/g, '');
      
      // 电话号码长度限制：中国大陆手机号为11位
      if (phoneNumber.length !== 11) {
        wx.showToast({
          title: '请输入11位有效的电话号码',
          icon: 'none',
          duration: 2000
        });
        return;
      }
      
      // 可选：进一步验证手机号格式（以1开头）
      if (!/^1[3-9]\d{9}$/.test(phoneNumber)) {
        wx.showToast({
          title: '请输入有效的手机号码',
          icon: 'none',
          duration: 2000
        });
        return;
      }
    }
    // 开始提交
    this.setData({ isSubmitting: true })
    // 提交到服务器
    setTimeout(() => {
      const data  = {
        opinionText: this.data.opinionText,
        tell: this.data.tell,
      }
      console.log(data)
      post(API.postOpinion,data)
      .then((resData) => {

      })
      
      // 显示成功提示
      wx.showToast({
        title: '感谢您的反馈！',
        icon: 'success',
        duration: 2000
      })

      // 重置表单并返回
      setTimeout(() => {
        this.setData({
          opinionText: '',
          tell: '',
          isSubmitting: false
        })
        
        // 返回上一页
        wx.navigateBack()
      }, 2000)
    }, 1000)
  }
})
    