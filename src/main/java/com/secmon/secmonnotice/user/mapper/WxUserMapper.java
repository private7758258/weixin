package com.secmon.secmonnotice.user.mapper;

import com.secmon.secmonnotice.user.entity.WxUser;
import java.util.List;

/**
* @author
* @since 2025-08-09
*/
public interface WxUserMapper  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(WxUser entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(WxUser entity);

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
    WxUser selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxUser> selectList();

    /**
     * desc: 根据条件查询
     */
    WxUser selectBy(WxUser entity);

    /**
     * desc: 查询用户会员状态
     */
    WxUser vipUser(WxUser user);
}

