package com.secmon.secmonnotice.user.service;

import com.secmon.secmonnotice.user.entity.WxOpinion;
import java.util.List;

/**
* @author 
* @since 2025-08-21
*/
public interface IWxOpinionService  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 是否成功
    */
    boolean save(WxOpinion entity);

    /**
    * 根据ID修改
    * @param entity 实体对象（含ID）
    * @return 是否成功
    */
    boolean updateById(WxOpinion entity);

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
    WxOpinion getById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxOpinion> list();
}

