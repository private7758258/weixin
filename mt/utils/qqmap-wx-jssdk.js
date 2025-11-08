// 正确引用：使用相对路径指向utils中的crypto-js文件
const CryptoJS = require('crypto-js.min.js'); // 注意这里的路径是'./'

/**
 * 生成腾讯地图签名
 * @param {Object} params 接口请求参数
 * @param {String} key 腾讯地图Key
 * @param {String} sk 腾讯地图SK
 * @returns {Object} 带签名的参数
 */
function generateSign(params, key, sk) {
  // 添加基础参数
  const baseParams = {
    key: key,
    timestamp: Math.floor(Date.now() / 1000),
    nonce_str: Math.random().toString(36).substr(2, 10)
  };

  // 合并参数
  const allParams = { ...params, ...baseParams };

  // 排序参数并生成签名串
  const sortedKeys = Object.keys(allParams).sort();
  let signStr = '';
  sortedKeys.forEach(key => {
    signStr += `${key}=${allParams[key]}&`;
  });

  // 拼接SK并加密
  signStr += `sk=${sk}`;
  const sign = CryptoJS.MD5(signStr).toString().toUpperCase();

  // 返回最终参数
  const { key: _, ...paramsWithoutKey } = allParams;
  return { ...paramsWithoutKey, sign };
}

module.exports = { generateSign };
