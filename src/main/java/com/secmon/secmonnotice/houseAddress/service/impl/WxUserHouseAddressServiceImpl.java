package com.secmon.secmonnotice.houseAddress.service.impl;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.secmon.secmonnotice.houseAddress.entity.WxUserHouseAddress;
import com.secmon.secmonnotice.houseAddress.mapper.WxUserHouseAddressMapper;
import com.secmon.secmonnotice.houseAddress.service.IWxUserHouseAddressService;
import com.secmon.secmonnotice.utils.login.UserContextUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

/**
* @author
* @since 2025-08-19
*/
@Service
public class WxUserHouseAddressServiceImpl   implements IWxUserHouseAddressService  {

   @Resource
   private WxUserHouseAddressMapper wxUserHouseAddressMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(WxUserHouseAddress entity) {
       //编辑
       if (!ObjectUtils.isEmpty(entity.getId())){
           this.updateById(entity);
           return true;
       }else{
           //新增
           Long currentUserId = UserContextUtil.getCurrentUserId();
           entity.setUserId(currentUserId);
           entity.setStatus(1);
           entity.setCreateTime(LocalDateTime.now());
           entity.setUpdateTime(LocalDateTime.now());
           return wxUserHouseAddressMapper.insert(entity) > 0;
       }
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxUserHouseAddress entity) {
     return wxUserHouseAddressMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxUserHouseAddressMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxUserHouseAddress getById(Long id) {
     return wxUserHouseAddressMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxUserHouseAddress> list() {
       Long currentUserId = UserContextUtil.getCurrentUserId();
       WxUserHouseAddress wxUserHouseAddress = new WxUserHouseAddress();
       wxUserHouseAddress.setUserId(currentUserId);
       return wxUserHouseAddressMapper.selectList(wxUserHouseAddress);
   }

    @Override
    public Boolean delById(Long id) {
        WxUserHouseAddress address = new WxUserHouseAddress();
        address.setId(id);
        address.setStatus(0);
        return this.updateById(address);
    }

    @Override
    public WxUserHouseAddress getCommunityByOne() {
        Long currentUserId = UserContextUtil.getCurrentUserId();
        return wxUserHouseAddressMapper.getCommunityByOne(currentUserId);
    }
}

