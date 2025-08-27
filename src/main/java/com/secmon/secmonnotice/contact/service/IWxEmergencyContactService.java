package com.secmon.secmonnotice.contact.service;

import com.secmon.secmonnotice.contact.entity.WxEmergencyContact;
import java.util.List;

/**
* @author
* @since 2025-08-19
*/
public interface IWxEmergencyContactService  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 是否成功
    */
    boolean save(WxEmergencyContact entity);

    /**
    * 根据ID修改
    * @param entity 实体对象（含ID）
    * @return 是否成功
    */
    boolean updateById(WxEmergencyContact entity);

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
    WxEmergencyContact getById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxEmergencyContact> list();

    /**
     * desc: 批量修改
     */
    boolean updateList(List<WxEmergencyContact> contacts);
}

