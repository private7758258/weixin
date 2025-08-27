package com.secmon.secmonnotice.houseAddress.service;

import com.secmon.secmonnotice.houseAddress.entity.WxUserHouseAddress;
import java.util.List;

/**
* @author
* @since 2025-08-19
*/
public interface IWxUserHouseAddressService  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 是否成功
    */
    boolean save(WxUserHouseAddress entity);

    /**
    * 根据ID修改
    * @param entity 实体对象（含ID）
    * @return 是否成功
    */
    boolean updateById(WxUserHouseAddress entity);

    /**
    * 根据ID删除
    * @param id 主键ID
    * @return 是否成功
    */
    boolean removeById(Long id);

    /**
    * 根据ID查询
    * @param id 主键ID
    * @return 实体对象
    */
    WxUserHouseAddress getById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxUserHouseAddress> list();

    /**
     * desc: 根据逻辑删除
     */
    Boolean delById(Long id);

    /**
     * desc: 查询最新一条小区信息
     */
    WxUserHouseAddress getCommunityByOne();
}

