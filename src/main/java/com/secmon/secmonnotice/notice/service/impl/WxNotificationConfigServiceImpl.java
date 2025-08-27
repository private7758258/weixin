package com.secmon.secmonnotice.notice.service.impl;

import com.secmon.secmonnotice.notice.entity.WxNotificationConfig;
import com.secmon.secmonnotice.notice.mapper.WxNotificationConfigMapper;
import com.secmon.secmonnotice.notice.service.IWxNotificationConfigService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import com.secmon.secmonnotice.utils.login.UserContextUtil;
/**
* @author
* @since 2025-08-20
*/
@Service
public class WxNotificationConfigServiceImpl   implements IWxNotificationConfigService  {

   @Resource
   private WxNotificationConfigMapper wxNotificationConfigMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxNotificationConfig entity) {

      Long currentUserId = UserContextUtil.getCurrentUserId();
      return wxNotificationConfigMapper.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxNotificationConfig entity) {
       Long currentUserId = UserContextUtil.getCurrentUserId();
       entity.setUserId(currentUserId.intValue());
       return wxNotificationConfigMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxNotificationConfigMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxNotificationConfig getById(Long id) {
     return wxNotificationConfigMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxNotificationConfig> list() {
     return wxNotificationConfigMapper.selectList();
   }


    /**
     * 根据ID查询
     * @return 实体对象
     */
    @Override
    public WxNotificationConfig getByOne() {
        Long currentUserId = UserContextUtil.getCurrentUserId();
        WxNotificationConfig notice = wxNotificationConfigMapper.getByUserId(currentUserId);
        if (notice == null){
            notice = new WxNotificationConfig();
            notice.setUserId(currentUserId.intValue());
            notice.setSmsNotify(false);
            notice.setPhoneNotify(false);
            notice.setWechatNotify(false);
            notice.setNotifyInterval(3);
            notice.setCreateTime(LocalDateTime.now());
            notice.setUpdateTime(LocalDateTime.now());
            wxNotificationConfigMapper.insert(notice);
        }
        return notice;
    }
}

