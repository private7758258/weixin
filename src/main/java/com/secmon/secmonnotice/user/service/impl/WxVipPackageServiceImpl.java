package com.secmon.secmonnotice.user.service.impl;

import com.secmon.secmonnotice.user.entity.WxVipPackage;
import com.secmon.secmonnotice.user.mapper.WxVipPackageMapper;
import com.secmon.secmonnotice.user.service.IWxVipPackageService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import com.secmon.secmonnotice.utils.login.UserContextUtil;
/**
* @author 
* @since 2025-08-26
*/
@Service
public class WxVipPackageServiceImpl   implements IWxVipPackageService  {

   @Resource
   private WxVipPackageMapper wxVipPackageMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxVipPackage entity) {

      Long currentUserId = UserContextUtil.getCurrentUserId();
      return wxVipPackageMapper.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxVipPackage entity) {
     return wxVipPackageMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxVipPackageMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxVipPackage getById(Long id) {
     return wxVipPackageMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxVipPackage> list() {
     return wxVipPackageMapper.selectList();
   }
 }

