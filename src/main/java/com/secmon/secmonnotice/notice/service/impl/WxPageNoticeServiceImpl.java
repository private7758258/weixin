package com.secmon.secmonnotice.notice.service.impl;

import com.secmon.secmonnotice.notice.entity.WxPageNotice;
import com.secmon.secmonnotice.notice.mapper.WxPageNoticeMapper;
import com.secmon.secmonnotice.notice.service.IWxPageNoticeService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import com.secmon.secmonnotice.utils.login.UserContextUtil;
/**
* @author
* @since 2025-08-21
*/
@Service
public class WxPageNoticeServiceImpl   implements IWxPageNoticeService  {

   @Resource
   private WxPageNoticeMapper wxPageNoticeMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxPageNotice entity) {

      Long currentUserId = UserContextUtil.getCurrentUserId();
      return wxPageNoticeMapper.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxPageNotice entity) {
     return wxPageNoticeMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxPageNoticeMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxPageNotice getById(Long id) {
     return wxPageNoticeMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxPageNotice> list() {
      List<WxPageNotice> wxPageNotices = wxPageNoticeMapper.selectList();
      return wxPageNotices;
   }

   @Override
   public WxPageNotice getByOne() {
      WxPageNotice pageNotice =wxPageNoticeMapper.getByOne();
      if (pageNotice == null) {
         pageNotice = new WxPageNotice();
         pageNotice.setUserId(UserContextUtil.getCurrentUserId().intValue());
         pageNotice.setAutoDial(false);
         pageNotice.setSubscribeLong(false);
         pageNotice.setSubscribeOnce(false);
         pageNotice.setSoundAlarm(false);
         pageNotice.setSubscribeAdd(0);
         pageNotice.setCreateTime(LocalDateTime.now());
         pageNotice.setUpdateTime(LocalDateTime.now());
         wxPageNoticeMapper.insert(pageNotice);
      }
      return pageNotice;
   }

   @Override
   public WxPageNotice getWxPageNotice(WxPageNotice  entity) {
      return wxPageNoticeMapper.getWxPageNotice(entity);
   }
}

