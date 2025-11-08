const { post, put, get, API } = require("../../../utils/request.js");
Page({
  data: {
    isEdit: false, // 是否编辑模式（true=编辑，false=新增）
    contactId: '', // 编辑时的联系人ID（对应表 id 字段）
    
    // 表单数据：字段与 wx_emergency_contact 表对齐
    contact: {
      name: '',        // 对应表 contact_name
      phone: '',       // 对应表 contact_phone
      relation: '',    // 对应表 contact_relation
      remark: '',      // 对应表 contact_remark（新增）
      isDefault: 0     // 对应表 is_default（1=默认，0=否）
    },
    
    // 下拉选择器选项
    relationOptions: ['家人', '朋友', '同事', '邻居', '其他'], // 关系枚举
    defaultOptions: ['否', '是'], // 是否默认选项
    
    // 选择器索引（用于回显）
    relationIndex: 0,
    defaultIndex: 0
  },

  onLoad(options) {
    // 1. 判断是否为编辑模式（从URL获取 contactId）
    const { id } = options;
    console.log(id)
    if (id) {
      this.setData({
        isEdit: true,
        contaId: id
      });
      // 编辑时：加载联系人详情（从表中获取数据）
      this.getContactDetail(id);
    }
  },

  /**
   * 编辑模式：从接口获取联系人详情（对应 wx_emergency_contact 表数据）
   */
  getContactDetail(id) {
    get(`${API.getEmergencyContactDetail}/${id}`)
      .then((resData) => {
        // 适配表字段到表单数据
        const contact = {
          name: resData.contactName || '',
          phone: resData.contactPhone || '',
          relation: resData.contactRelation || '',
          remark: resData.contactRemark || '', // 表中备注字段
          isDefault: resData.isDefault || 0   // 表中默认联系人字段
        };

        // 同步选择器索引（用于回显）
        const relationIndex = this.data.relationOptions.findIndex(
          item => item === contact.relation
        );

        this.setData({
          contact,
          relationIndex: relationIndex > -1 ? relationIndex : 0,
          defaultIndex: contact.isDefault === 1 ? 1 : 0
        });
      })
      .catch((err) => {
        console.error("获取联系人详情失败：", err);
        wx.showToast({ title: "加载失败，请重试", icon: "none" });
        // 加载失败返回上一页
        setTimeout(() => wx.navigateBack(), 1500);
      });
  },

  // 姓名输入变化
  onNameChange(e) {
    this.setData({
      "contact.name": e.detail.value.trim()
    });
  },

  // 手机号输入变化
  onPhoneChange(e) {
    this.setData({
      "contact.phone": e.detail.value.trim()
    });
  },

  // 关系选择变化（picker）
  onRelationChange(e) {
    const index = e.detail.value;
    const relation = this.data.relationOptions[index];
    this.setData({
      relationIndex: index,
      "contact.relation": relation
    });
  },

  // 备注输入变化
  onRemarkChange(e) {
    this.setData({
      "contact.remark": e.detail.value.trim()
    });
  },

  // 是否默认联系人选择变化（picker）
  onDefaultChange(e) {
    const index = e.detail.value;
    const isDefault = index === 1 ? 1 : 0; // 映射为表中 is_default 字段（1/0）
    this.setData({
      defaultIndex: index,
      "contact.isDefault": isDefault
    });
  },

  /**
   * 保存联系人：区分新增（POST）/编辑（PUT），字段对应表结构
   */
  saveContact() {
    const { isEdit, contactId, contact } = this.data;

    // 1. 表单校验（必填项）
    if (!contact.name) {
      wx.showToast({ title: "请输入联系人姓名", icon: "none" });
      return;
    }
    if (!contact.phone || !/^1[3-9]\d{9}$/.test(contact.phone)) {
      wx.showToast({ title: "请输入正确的11位手机号", icon: "none" });
      return;
    }
    if (!contact.relation) {
      wx.showToast({ title: "请选择与老人的关系", icon: "none" });
      return;
    }

    // 2. 构造请求数据（与 wx_emergency_contact 表字段对齐）
    const requestData = {
      id: this.data.contaId,
      userId: wx.getStorageSync('userId'), // 关联当前用户（表中 user_id 字段）
      contactName: contact.name,
      contactPhone: contact.phone,         // 原始手机号，后端统一脱敏存储
      contactRelation: contact.relation,
      contactRemark: contact.remark,       // 表中备注字段
      isDefault: contact.isDefault,        // 表中是否默认字段
      status: 1                             // 表中状态字段（1=正常）
    };

    // 3. 显示加载提示
    wx.showLoading({ title: isEdit ? "更新中..." : "保存中..." });

    // 4. 区分新增/编辑接口（对应表的 INSERT/PUT 操作）
    const requestPromise = isEdit
      ? put(API.updateEmergencyContact, requestData) // 编辑：PUT
      : post(API.addEmergencyContact, requestData);                     // 新增：POST

    requestPromise
      .then(() => {
        wx.showToast({
          title: isEdit ? "更新联系人成功" : "添加联系人成功",
          icon: "success",
          duration: 1500
        });
        // 成功后返回上一页（刷新联系人列表）
        setTimeout(() => wx.navigateBack(), 1500);
      })
      .catch((err) => {
        wx.showToast({
          title: err.message || `${isEdit ? "更新" : "添加"}失败`,
          icon: "none"
        });
      })
      .finally(() => {
        wx.hideLoading();
      });
  }
});