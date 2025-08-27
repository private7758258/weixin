package com.secmon.secmonnotice.notice.mapper;

import com.secmon.secmonnotice.notice.entity.WxNotificationConfig;
import java.util.List;

/**
* @author
* @since 2025-08-20
*/
public interface WxNotificationConfigMapper  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(WxNotificationConfig entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(WxNotificationConfig entity);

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
    WxNotificationConfig selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxNotificationConfig> selectList();

    /**
     * desc: 根据userId查询通知设置
     */
    WxNotificationConfig getByUserId(Long currentUserId);
}

