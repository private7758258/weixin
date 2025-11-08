// pages/contacts/contacts.js
const app = getApp();
const { get, del, API } = require("../../../utils/request.js");

Page({
  data: {
    contacts: [],       // 联系人列表（用于页面渲染）
    isLoading: false,   // 加载状态标记（提升用户体验）
    emptyImg: "https://picsum.photos/seed/emptyContact/160/160" // 空状态图标
  },

  /**
   * 页面加载：初始化加载联系人
   */
  onLoad() {
    // 初始化时若全局有数据，先渲染再同步接口（避免空白）
    if (app.globalData.emergencyContacts?.length) {
      this.setData({ contacts: app.globalData.emergencyContacts });
    }
    // 加载最新数据（接口优先级高于全局缓存）
    this.loadContacts();
  },

  /**
   * 页面显示：每次返回都刷新，确保数据最新
   */
  onShow() {
    this.loadContacts();
  },

  /**
   * 核心：加载联系人列表（接口获取+全局数据同步）
   */
  loadContacts(e) {
    // 显示加载状态
    this.setData({ isLoading: true });

    // 调用接口获取最新联系人（关联当前用户，需传userId）
    get(`${API.getEmergencyContactList}`)
      .then((resData) => {
        console.log("接口返回联系人列表：", resData);
        // 1. 数据格式适配（确保字段与页面渲染匹配）
        const formattedContacts = resData.map((item) => ({
          id: item.id || "", // 表主键ID（必传，用于编辑/删除）
          name: item.contactName || "未命名", // 对应表contact_name字段
          phone: item.contactPhone || "", // 对应表contact_phone（脱敏后）
          relation: item.contactRelation || "未设置", // 对应表contact_relation
          remark: item.contactRemark || "", // 对应表contact_remark（备注）
          isDefault: item.isDefault || 0 // 对应表is_default（1=默认联系人）
        }));

        // 2. 同步到全局数据（供其他页面使用）
        app.globalData.emergencyContacts = formattedContacts;

        // 3. 更新页面渲染数据
        this.setData({ contacts: formattedContacts });
      })
      .catch((err) => {
        console.error("加载联系人失败：", err);
        // 错误处理：优先用全局缓存数据，避免页面空白
        if (app.globalData.emergencyContacts?.length) {
          this.setData({ contacts: app.globalData.emergencyContacts });
          wx.showToast({
            title: "加载失败，使用缓存数据",
            icon: "none",
            duration: 1500
          });
        } else {
          // 无缓存时显示空状态
          this.setData({ contacts: [] });
          wx.showToast({
            title: err.message || "获取联系人失败",
            icon: "none",
            duration: 1500
          });
        }
      })
      .finally(() => {
        // 无论成功失败，关闭加载状态
        this.setData({ isLoading: false });
      });
  },

  /**
   * 跳转到添加联系人页面（路径修复：与编辑页统一目录）
   */
  addContact() {
    wx.navigateTo({
      url: "/pages/settings/addContact/addContact" // 与编辑页路径目录一致，避免404
    });
  },

  /**
   * 跳转到编辑联系人页面（修复路径错误+传完整数据）
   */
  editContact(e) {
    console.log(e)
    const contactId = e.currentTarget.dataset.id;
    if (!contactId) {
      wx.showToast({ title: "联系人ID无效", icon: "none" });
      return;
    }

    // 1. 找到当前要编辑的联系人完整数据
    const currentContact = this.data.contacts.find(
      (item) => item.id === contactId
    );
    if (!currentContact) {
      wx.showToast({ title: "未找到该联系人", icon: "none" });
      return;
    }

    // 2. 跳转到编辑页（传ID+完整数据，避免编辑页重复调接口）
    wx.navigateTo({
      url: `/pages/settings/addContact/addContact?id=${contactId}`,
      // 额外传数据到编辑页（可选，优化体验）
      events: {},
      success: (res) => {
        res.eventChannel.emit("acceptContactData", {
          contact: currentContact
        });
      }
    });
  },

  /**
   * 删除联系人（接口删除+全局数据同步+页面刷新）
   */
  deleteContact(e) {
    const contactId = e.currentTarget.dataset.id;
    const contactName = e.currentTarget.dataset.name; // 从事件中取联系人姓名
    if (!contactId) {
      wx.showToast({ title: "联系人ID无效", icon: "none" });
      return;
    }

    // 二次确认弹窗（带联系人姓名，更友好）
    wx.showModal({
      title: "确认删除",
      content: `确定要删除联系人「${contactName || "未命名"}」吗？删除后不可恢复`,
      confirmColor: "#ff4d4f", // 确认按钮红色（危险操作提示）
      cancelColor: "#666",
      success: (res) => {
        if (res.confirm) {
          // 显示删除中状态
          wx.showLoading({ title: "删除中..." });

          // 1. 调用接口删除（逻辑删除：更新表status=0）
          del(`${API.deleteEmergencyContact}/${contactId}`, {
            userId: wx.getStorageSync("userId") // 传userId确保权限
          })
            .then(() => {
              // 2. 同步更新全局数据
              app.globalData.emergencyContacts = app.globalData.emergencyContacts.filter(
                (item) => item.id !== contactId
              );

              // 3. 刷新页面列表
              this.loadContacts();

              // 4. 提示成功
              wx.showToast({ title: "删除成功", icon: "success" });
            })
            .catch((err) => {
              console.error("删除联系人失败：", err);
              // 错误处理：本地过滤（避免接口失败但用户以为删除成功）
              wx.showToast({
                title: err.message || "删除失败，请重试",
                icon: "none"
              });
            })
            .finally(() => {
              wx.hideLoading();
            });
        }
      }
    });
  },

  /**
   * 拨打电话（增加手机号校验+脱敏处理）
   */
  callContact(e) {
    let phoneNumber = e.currentTarget.dataset.phone;
    if (!phoneNumber) {
      wx.showToast({ title: "手机号无效", icon: "none" });
      return;
    }

    // 处理脱敏手机号（若接口返回带*，需去除）
    phoneNumber = phoneNumber.replace(/\*/g, "");
    // 手机号格式校验（11位数字）
    if (!/^1[3-9]\d{9}$/.test(phoneNumber)) {
      wx.showToast({ title: "手机号格式错误", icon: "none" });
      return;
    }

    // 二次确认拨打电话
    wx.showModal({
      title: "确认拨打",
      content: `是否拨打 ${phoneNumber}`,
      confirmColor: "#07c160",
      success: (res) => {
        if (res.confirm) {
          wx.makePhoneCall({
            phoneNumber: phoneNumber,
            fail: () => {
              wx.showToast({ title: "拨打失败，请检查网络", icon: "none" });
            }
          });
        }
      }
    });
  }
});