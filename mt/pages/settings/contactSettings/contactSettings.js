const app = getApp()
const { get, put, del, API } = require("../../../utils/request.js");

Page({
  data: {
    // 通知方式设置（与后端表字段对应）
    notificationMethods: {
      phoneNotify: false,    // 对应表 phone_notify
      smsNotify: false,      // 对应表 sms_notify
      wechatNotify: false   // 对应表 wechat_notify
    },
    // 通知间隔选项（值与后端表 notify_interval 字段映射）
    intervalOptions: ['1分钟', '3分钟', '5分钟', '10分钟', '15分钟'],
    intervalIndex: 1,  // 默认3分钟（对应表 notify_interval=3）
    // 联系人列表（按通知顺序排列）
    contacts: [],
    // 加载状态（提升用户体验）
    isLoading: false,
    // 操作状态（避免重复点击）
    isOperating: false,
    // 长按拖动相关状态（兼容保留）
    tempContacts: [], 
    dragIndex: -1,
    dragStartY: 0,
    itemHeight: 0
  },

  onLoad() {
    // 初始加载：先显示加载提示，再请求数据
    this.setData({ isLoading: true });
    // 并行加载设置和联系人（提升效率）
    Promise.all([this.loadSettings(), this.loadContacts()])
      .finally(() => {
        this.setData({ isLoading: false });
      });
  },
/**
   * 上移联系人：当前项与上一项交换位置
   */
  moveContactUp(e) {
    const { index } = e.currentTarget.dataset;
    const { contacts } = this.data;

    // 安全校验：首项无法上移（避免数组越界）
    if (index === 0) return;

    // 交换当前项与上一项（ES6 解构赋值）
    const newContacts = [...contacts];
    [newContacts[index], newContacts[index - 1]] = [newContacts[index - 1], newContacts[index]];

    // 更新页面列表
    this.setData({ contacts: newContacts });

    // 可选：同步更新本地缓存的排序（避免页面刷新丢失）
    this.syncContactOrder(newContacts);
  },

  /**
   * 下移联系人：当前项与下一项交换位置
   */
  moveContactDown(e) {
    const { index } = e.currentTarget.dataset;
    const { contacts } = this.data;
    console.log(index)
    // 安全校验：末项无法下移（避免数组越界）
    if (index === contacts.length - 1) return;

    // 交换当前项与下一项
    const newContacts = [...contacts];
    [newContacts[index], newContacts[index + 1]] = [newContacts[index + 1], newContacts[index]];

    // 更新页面列表
    this.setData({ contacts: newContacts });

    // 可选：同步更新本地缓存的排序
    this.syncContactOrder(newContacts);
  },
  /**
   * 同步联系人顺序到本地缓存（辅助方法）
   */
  syncContactOrder(contacts) {
    const contactOrder = contacts.map(item => item.id); // 提取 ID 排序
    wx.setStorageSync('contactOrder', contactOrder);
  },

  /**
   * 加载设置：优先从后端接口获取，本地缓存兜底
   */
  loadSettings() {
    return new Promise((resolve) => {
      // 1. 先请求后端接口获取最新设置
      get(API.getNoticeConfig)
        .then((resData) => {
          console.log(resData)
          // 映射后端表数据到页面字段
          this.setData({
            notificationMethods: {
              phoneNotify: resData.phoneNotify, // 后端存1/0，转布尔值
              smsNotify: resData.smsNotify,
              wechatNotify: resData.wechatNotify
            },
            // 匹配间隔选项索引（后端返回分钟数，如3→索引1）
            intervalIndex: this.data.intervalOptions.findIndex(
              item => item === `${resData.notifyInterval}分钟`
            ) || 1 // 兜底默认3分钟
          });
          console.log(this.data.notificationMethods)
          // 同步到本地缓存（下次加载可兜底）
          wx.setStorageSync('notificationSettings', {
            methods: this.data.notificationMethods,
            intervalIndex: this.data.intervalIndex
          });
        })
        .catch((err) => {
          // 2. 接口失败，用本地缓存兜底
          const savedSettings = wx.getStorageSync('notificationSettings');
          if (savedSettings) {
            this.setData({
              notificationMethods: savedSettings.methods || this.data.notificationMethods,
              intervalIndex: savedSettings.intervalIndex !== undefined ? savedSettings.intervalIndex : 1
            });
          }
        })
        .finally(() => {
          resolve();
        });
    });
  },

  /**
   * 加载联系人：后端接口获取+按通知顺序排序
   */
  loadContacts() {
    return new Promise((resolve) => {
      // 1. 请求后端获取联系人列表+通知顺序
      get(API.getEmergencyContactList)
        .then((resData) => {
          console.log("通知顺序")
          console.log(resData)
          // resData结构：[{id, name, phone, relation, notify_order}, ...]
          // 按后端返回的notify_order排序（数字越小越先通知）
          const orderedContacts = resData.sort((a, b) => a.notifyOrder - b.notifyOrder);
          
          this.setData({ contacts: orderedContacts });
          // 同步到全局和缓存（供其他页面使用）
          app.globalData.contacts = orderedContacts;
          wx.setStorageSync('contacts', orderedContacts);
          // 同步联系人ID排序（供本地调整顺序兜底）
          wx.setStorageSync('contactOrder', orderedContacts.map(item => item.id));
        })
        .catch((err) => {
          console.error('加载联系人失败：', err);
          // 2. 接口失败，用全局/缓存兜底
          if (app.globalData.contacts && app.globalData.contacts.length) {
            this.loadContactsFromCache(); // 调用本地缓存加载逻辑
          } else {
            this.setData({ contacts: [] });
          }
        })
        .finally(() => {
          resolve();
        });
    });
  },

  /**
   * 本地缓存加载联系人（接口失败时兜底）
   */
  loadContactsFromCache() {
    const contacts = app.globalData.contacts;
    const contactOrder = wx.getStorageSync('contactOrder') || [];
    let orderedContacts = [];

    if (contactOrder.length) {
      // 按缓存顺序排列
      contactOrder.forEach(id => {
        const contact = contacts.find(item => item.id === id);
        if (contact) orderedContacts.push(contact);
      });
      // 补充未排序的联系人
      contacts.forEach(contact => {
        if (!contactOrder.includes(contact.id) && !orderedContacts.some(c => c.id === contact.id)) {
          orderedContacts.push(contact);
        }
      });
    } else {
      orderedContacts = [...contacts];
    }

    this.setData({ contacts: orderedContacts });
  },

  // 电话通知开关变化
  onPhoneChange(e) {
    this.setData({ 'notificationMethods.phoneNotify': e.detail.value });
  },

  // 短信通知开关变化
  onSmsChange(e) {
    this.setData({ 'notificationMethods.smsNotify': e.detail.value });
  },

  // 微信通知开关变化
  onWechatChange(e) {
    this.setData({ 'notificationMethods.wechatNotify': e.detail.value });
  },

  // 通知间隔变化
  onIntervalChange(e) {
    this.setData({ intervalIndex: e.detail.value });
  },

  /**
   * 保存设置：调用后端修改接口（通知方式+联系人顺序）
   */
  saveSettings() {
    // 防重复点击
    if (this.data.isOperating) return;
    this.setData({ isOperating: true });
    // 1. 验证至少选择一种通知方式
    const hasMethod = this.data.notificationMethods.phoneNotify || 
                      this.data.notificationMethods.smsNotify || 
                      this.data.notificationMethods.wechatNotify;
    if (!hasMethod) {
      wx.showToast({ title: '请至少选择一种通知方式', icon: 'none' });
      this.setData({ isOperating: false });
      return;
    }

    // 2. 构造提交给后端的数据（与表字段对齐）
    const submitData = {
      // 通知方式：布尔值转1/0（后端表存数值）
      phoneNotify: this.data.notificationMethods.phoneNotify ? 1 : 0,
      smsNotify: this.data.notificationMethods.smsNotify ? 1 : 0,
      wechatNotify: this.data.notificationMethods.wechatNotify ? 1 : 0,
      // 通知间隔：从选项中提取分钟数（如“3分钟”→3）
      notifyInterval: parseInt(this.data.intervalOptions[this.data.intervalIndex]),
      // 联系人通知顺序：构造{contact_id: 1, notify_order: 1}格式
      contactOrderList: this.data.contacts.map((item, index) => ({
        contact_id: item.id,
        notify_order: index + 1 // 顺序从1开始
      }))
    };
    // 联系人通知顺序同步后端
    this.syncNotifyOrderToBackend(this.data.contacts);
    // 3. 调用后端修改接口（一次提交所有设置）
    put(API.updateNoticeConfig, submitData)
      .then(() => {
        wx.showToast({ title: '设置保存成功', icon: 'success' });
        // 同步到本地缓存
        wx.setStorageSync('notificationSettings', {
          methods: this.data.notificationMethods,
          intervalIndex: this.data.intervalIndex
        });
        wx.setStorageSync('contactOrder', this.data.contacts.map(item => item.id));
        // 返回上一页
        setTimeout(() => {
          wx.navigateBack();
        }, 1500);
      })
      .catch((err) => {
        console.error('保存设置失败：', err);
        wx.showToast({ title: err.message || '保存失败，请重试', icon: 'none' });
      })
      .finally(() => {
        this.setData({ isOperating: false });
      });
  },

  /**
   * 跳转到添加联系人页面
   */
  navigateToAddContact() {
    wx.navigateTo({
      url: '/pages/contacts/contacts?type=add' // 携带type标识是“添加”操作
    });
  },



   // 上移联系人
   moveContactUp: function(e) {
    const currentId = e.currentTarget.dataset.id;
    const currentNotifyOrder = e.currentTarget.dataset.notifyOrder;
    const contacts = [...this.data.contacts];
    
    // 找到当前项和上一项的索引
    const currentIndex = contacts.findIndex(item => item.id === currentId);
    const prevIndex = currentIndex - 1;
    
    // 确保上一项存在
    if (prevIndex >= 0) {
      // 交换位置
      [contacts[currentIndex], contacts[prevIndex]] = [contacts[prevIndex], contacts[currentIndex]];
      
      // 更新notifyOrder值
      contacts[currentIndex].notifyOrder = currentNotifyOrder;
      contacts[prevIndex].notifyOrder = currentNotifyOrder - 1;
      
      // 更新数据
      this.setData({ contacts });
    }
  },
  /**
   * 同步notifyOrder到后端（批量更新，减少接口请求）
   */
  syncNotifyOrderToBackend(contacts) {
    // 构造后端需要的格式：[{contactId, notifyOrder}, ...]
    const orderList = contacts.map(item => ({
      id: item.id,
      notifyOrder: item.notifyOrder
    }));
    console.log("同步顺序")
    console.log(orderList)
    put(API.putContactList, orderList)
      .catch(err => {
        console.error("同步顺序失败：", err);
        wx.showToast({ title: "顺序保存失败", icon: "none" });
        // 失败回滚：重新加载列表
        this.loadContacts();
      });
  },
  // 下移联系人
  moveContactDown: function(e) {
    const currentId = e.currentTarget.dataset.id;
    const currentNotifyOrder = e.currentTarget.dataset.notifyOrder;
    const contacts = [...this.data.contacts];
    
    // 找到当前项和下一项的索引
    const currentIndex = contacts.findIndex(item => item.id === currentId);
    const nextIndex = currentIndex + 1;
    
    // 确保下一项存在
    if (nextIndex < contacts.length) {
      // 交换位置
      [contacts[currentIndex], contacts[nextIndex]] = [contacts[nextIndex], contacts[currentIndex]];
      
      // 更新notifyOrder值
      contacts[currentIndex].notifyOrder = currentNotifyOrder;
      contacts[nextIndex].notifyOrder = currentNotifyOrder + 1;
      
      // 更新数据
      this.setData({ contacts });
    }
  },
  

  
})