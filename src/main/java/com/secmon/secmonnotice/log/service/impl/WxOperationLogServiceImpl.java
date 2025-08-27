package com.secmon.secmonnotice.log.service.impl;

import com.secmon.secmonnotice.log.entity.WxOperationLog;
import com.secmon.secmonnotice.log.mapper.WxOperationLogMapper;
import com.secmon.secmonnotice.log.service.IWxOperationLogService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
* @author 
* @since 2025-08-09
*/
@Service
public class WxOperationLogServiceImpl   implements IWxOperationLogService  {

   @Resource
   private WxOperationLogMapper wxOperationLogMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxOperationLog entity) {
     return wxOperationLogMapper.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxOperationLog entity) {
     return wxOperationLogMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxOperationLogMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxOperationLog getById(Long id) {
     return wxOperationLogMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxOperationLog> list() {
     return wxOperationLogMapper.selectList();
   }
 }

