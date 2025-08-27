package com.secmon.secmonnotice.contact.service.impl;

import com.secmon.secmonnotice.contact.entity.WxEmergencyContact;
import com.secmon.secmonnotice.contact.mapper.WxEmergencyContactMapper;
import com.secmon.secmonnotice.contact.service.IWxEmergencyContactService;
import com.secmon.secmonnotice.utils.login.UserContextUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
* @author
* @since 2025-08-19
*/
@Service
public class WxEmergencyContactServiceImpl   implements IWxEmergencyContactService  {

   @Resource
   private WxEmergencyContactMapper wxEmergencyContactMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxEmergencyContact entity) {
       Long currentUserId = UserContextUtil.getCurrentUserId();
       entity.setUserId(currentUserId);
       entity.setStatus(1);
       entity.setCreateTime(LocalDateTime.now());
       entity.setUpdateTime(LocalDateTime.now());
        return wxEmergencyContactMapper.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxEmergencyContact entity) {
       Long currentUserId = UserContextUtil.getCurrentUserId();
       entity.setUserId(currentUserId);
        return wxEmergencyContactMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxEmergencyContactMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxEmergencyContact getById(Long id) {
     return wxEmergencyContactMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxEmergencyContact> list() {
     return wxEmergencyContactMapper.selectList();
   }

    @Override
    public boolean updateList(List<WxEmergencyContact> contacts) {
       return wxEmergencyContactMapper.updateList(contacts) > 0;
    }
}

