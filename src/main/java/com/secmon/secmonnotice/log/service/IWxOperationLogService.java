package com.secmon.secmonnotice.log.service;

import com.secmon.secmonnotice.log.entity.WxOperationLog;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author
* @since 2025-08-09
*/
public interface IWxOperationLogService  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 是否成功
    */
    boolean save(WxOperationLog entity);

    /**
    * 根据ID修改
    * @param entity 实体对象（含ID）
    * @return 是否成功
    */
    boolean updateById(WxOperationLog entity);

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
    WxOperationLog getById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxOperationLog> list();
}

