package com.secmon.secmonnotice.notice.mapper;

import com.secmon.secmonnotice.notice.entity.WxPageNotice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author
* @since 2025-08-21
*/
public interface WxPageNoticeMapper  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(WxPageNotice entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(WxPageNotice entity);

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
    WxPageNotice selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxPageNotice> selectList();


    /**
     * desc: 根据登录用户查询单个
     */
    WxPageNotice getByOne();

    /**
     * desc: 根据用户id查询
     */
    WxPageNotice getWxPageNotice(@Param("notice") WxPageNotice   notice);
}

