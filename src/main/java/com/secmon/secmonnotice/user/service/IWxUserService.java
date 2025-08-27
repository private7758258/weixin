package com.secmon.secmonnotice.user.service;

import com.secmon.secmonnotice.common.Result;
import com.secmon.secmonnotice.user.entity.WxUser;
import java.util.List;

/**
* @author
* @since 2025-08-09
*/
public interface IWxUserService  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 是否成功
    */
    Result save(WxUser entity);

    /**
    * 根据ID修改
    * @param entity 实体对象（含ID）
    * @return 是否成功
    */
    boolean updateById(WxUser entity);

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
    WxUser getById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<WxUser> list();

    /**
     * desc: 用户登录
     */
    WxUser selectByTellAndPassword(String phone, String passwordHash,String openid) throws Exception;

    /**
     * desc: 条件查询用户
     */
    WxUser selectUser(WxUser wxUser);

    /**
     * desc: 查询用户会员状态
     */
    WxUser vipUser(WxUser user);
}

