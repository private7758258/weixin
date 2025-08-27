package com.secmon.secmonnotice.houseAddress.mapper;

import com.secmon.secmonnotice.houseAddress.entity.WxUserHouseAddress;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author
* @since 2025-08-19
*/
public interface WxUserHouseAddressMapper  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(WxUserHouseAddress entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(WxUserHouseAddress entity);

    /**
    * 根据ID删除
    * @param id 主键ID
    * @return 影响行数
    */
    int deleteById(Long id);

    /**
    * 根据ID查询
    * @param id 主键ID
    * @return 实体对象
    */
    WxUserHouseAddress selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxUserHouseAddress> selectList(@Param("houseAddress") WxUserHouseAddress address);

    /**
     * desc: 查询最新一条小区信息
     */
    WxUserHouseAddress getCommunityByOne(Long UserId);
}

