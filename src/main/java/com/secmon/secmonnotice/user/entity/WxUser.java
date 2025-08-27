package com.secmon.secmonnotice.user.entity;

import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
* 系统用户表
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private String wxLoginCode;

    private String phoneCode;

    private Integer userId;

    private String username;

    private String openid;

    private String passwordHash;

            /**
            * 1:物业 2:养老院 3:医院 4:个人 5:政府机构
            */
    private Integer role;

            /**
            * 是否为会员：0=非会员，1=会员
            */
    private Integer isVip;

            /**
            * 会员等级：0=非会员，1=普通会员，2=高级会员
            */
    private Integer vipLevel;

            /**
            * 判断会员是否到期：0=未到期，1=已到期
            */
    private Integer isExpireSoon;

    private String phone;

    private LocalDateTime createTime;

    private LocalDateTime vipExpireTime;


}
