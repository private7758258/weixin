// config/api.js
// 基础域名（统一配置，后期改域名只需改这里）
//本地环境
const BASE_URL = "http://192.168.1.29:9900";
// 生产环境
// const BASE_URL = "http://47.94.1.227:9900";

// 接口地址集合（按业务模块划分）
const API = {
  // 登录相关接口
  login: `${BASE_URL}/wx/login`, // 登录接口
  //会员
  getVipStatus: `${BASE_URL}/user/wxUser/vipUser`, // 查询会员状态
  getVipPackage: `${BASE_URL}/user/vipPackage`,  //查询会员套餐
  //查询登录用户信息
  // selectLoginUser: `${BASE_URL}/user/wxUser/loginUser/`, // 查询登录者用户信息
  //我的设置-我的小区信息
  getCommunityByOne:`${BASE_URL}/houseAddress/wxUserHouseAddress/getCommunityByOne`,//查询一条最新小区信息
  insertCommunityInfo:`${BASE_URL}/houseAddress/wxUserHouseAddress`,//新增小区信息
  getCommunityInfo:`${BASE_URL}/houseAddress/wxUserHouseAddress`,//查询小区列表信息
  getCommunityById:`${BASE_URL}/houseAddress/wxUserHouseAddress`,//根据id查询小区列表信息
  deleteCommunityById:`${BASE_URL}/houseAddress/wxUserHouseAddress/del`,//根据id查询小区列表信息
  //紧急联系人
  updateEmergencyContact:`${BASE_URL}/contact/emergencyContact`,//编辑
  putContactList:`${BASE_URL}/contact/emergencyContact/putContactList`,//批量修改
  addEmergencyContact:`${BASE_URL}/contact/emergencyContact`,//新增
  getEmergencyContactList:`${BASE_URL}/contact/emergencyContact`,//列表
  getEmergencyCount:`${BASE_URL}/contact/emergencyContact/getEmergencyCount`,//查询紧急联系人数量
  getEmergencyContactDetail:`${BASE_URL}/contact/emergencyContact/getById`,//根据id查询紧急联系人
  deleteEmergencyContact:`${BASE_URL}/contact/emergencyContact`,//根据id查询紧急联系人
  //用户通知设置
  updateNoticeConfig:`${BASE_URL}/notice/noticeConfig`,//编辑
  getNoticeConfig:`${BASE_URL}/notice/noticeConfig/getByOne`,//查询
  //告警功能设置
  getNoticeConfig:`${BASE_URL}/notice/pageNotice/getByOne`,//查询
  updateNoticeConfig:`${BASE_URL}/notice/pageNotice`,//修改
  sendAlarmMsg: `${BASE_URL}/trigger-alarm`,//推送告警
  //历史告警
  getAlarmHistory: `${BASE_URL}/alarm/wxAlarm/list`, //查询历史告警
  //告警详情
  getDetailAlarmHistory: `${BASE_URL}/alarm/wxAlarm/detail`, //查询历史告警详情
  //意见箱
  postOpinion:`${BASE_URL}/user/wxOpinion`,//新增
};

// 导出接口配置，供其他页面使用
module.exports = API;