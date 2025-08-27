package com.secmon.secmonnotice.user.mapper;

import com.secmon.secmonnotice.user.entity.WxOpinion;
import java.util.List;

/**
* @author 
* @since 2025-08-21
*/
public interface WxOpinionMapper  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(WxOpinion entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(WxOpinion entity);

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
    WxOpinion selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxOpinion> selectList();
}

