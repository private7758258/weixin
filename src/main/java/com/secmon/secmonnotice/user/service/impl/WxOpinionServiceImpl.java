package com.secmon.secmonnotice.user.service.impl;

import com.secmon.secmonnotice.user.entity.WxOpinion;
import com.secmon.secmonnotice.user.mapper.WxOpinionMapper;
import com.secmon.secmonnotice.user.service.IWxOpinionService;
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
public class WxOpinionServiceImpl   implements IWxOpinionService  {

   @Resource
   private WxOpinionMapper wxOpinionMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxOpinion entity) {
      entity.setCreateTime(LocalDateTime.now());
      return wxOpinionMapper.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxOpinion entity) {
     return wxOpinionMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxOpinionMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxOpinion getById(Long id) {
     return wxOpinionMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxOpinion> list() {
     return wxOpinionMapper.selectList();
   }
 }

