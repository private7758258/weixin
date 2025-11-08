// utils/request.js
// 1. 引入接口基础配置
const API = require("../config/api.js");

// 2. 封装核心请求函数
const request = (options = {}) => {
  // 默认配置：method 默认为 GET，header 默认为 JSON 格式
  const defaultOptions = {
    method: options.method || "GET",
    header: {
      "content-type": "application/json", // 默认 Content-Type
      "token": wx.getStorageSync("userToken") || "" // 自动携带 Token
    },
    failToast: options.failToast === false ? false : true // 统一错误提示开关
  };

  // 合并用户传入的配置（用户配置优先级更高）
  const finalOptions = { ...defaultOptions, ...options };

  // 3. 发起微信请求
  return new Promise((resolve, reject) => {
    wx.request({
      ...finalOptions,
      // 4. 请求成功处理
      success: (res) => {
        const { code, message, data } = res.data || {};

        // 业务逻辑判断（根据后端统一返回格式调整）
        if (code === 200) {
          resolve(data); // 成功：返回接口数据
        } else {
          // 业务错误处理
          const errMsg = message || "接口请求失败";
          if (finalOptions.failToast) {
            wx.showToast({ title: errMsg, icon: "none", duration: 1500 });
          }
          reject(new Error(errMsg));
        }
      },
      // 5. 请求失败处理（网络错误等）
      fail: (err) => {
        const errMsg = err.errMsg || "网络异常，请稍后重试";
        if (finalOptions.failToast) {
          wx.showToast({ title: errMsg, icon: "none", duration: 1500 });
        }
        reject(err);
      },
      // 6. 请求完成回调
      complete: () => {
        if (finalOptions.showLoading !== false) {
          wx.hideLoading();
        }
      }
    });
  });
};

// 7. 封装 HTTP 方法快捷调用（GET/POST/DELETE/PUT）
const get = (url, data = {}, options = {}) => {
  return request({ url, method: "GET", data, ...options });
};

const post = (url, data = {}, options = {}) => {
  return request({ url, method: "POST", data, ...options });
};

// 新增：DELETE 方法（用于删除资源）
const del = (url, data = {}, options = {}) => {
  // 注意：微信小程序中 method 需大写，且 delete 是关键字，方法名用 del
  return request({ url, method: "DELETE", data, ...options });
};

// 新增：PUT 方法（用于全量更新资源，与 POST 语义区分）
const put = (url, data = {}, options = {}) => {
  // 通常用 PUT 表示全量更新，PATCH 表示部分更新，这里统一封装为 update
  return request({ url, method: "PUT", data, ...options });
};

// 8. 导出工具类
module.exports = {
  request,
  get,
  post,
  del,   // 导出 DELETE 方法
  put,// 导出 PUT 方法
  API
};
