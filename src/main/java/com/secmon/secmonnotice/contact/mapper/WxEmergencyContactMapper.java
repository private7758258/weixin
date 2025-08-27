package com.secmon.secmonnotice.contact.mapper;

import com.secmon.secmonnotice.contact.entity.WxEmergencyContact;
import java.util.List;

/**
* @author
* @since 2025-08-19
*/
public interface WxEmergencyContactMapper  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(WxEmergencyContact entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(WxEmergencyContact entity);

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
    WxEmergencyContact selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxEmergencyContact> selectList();

    Integer updateList(List<WxEmergencyContact> contacts);
}

