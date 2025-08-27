package com.secmon.secmonnotice.notice.entity;


import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
* 用户通知设置
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxNotificationConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 用户唯一标识（关联用户表）
    */
    private Integer userId;

    /**
    * 电话通知开关（1:开，0:关）
    */
    private Boolean phoneNotify;

    /**
    * 短信通知开关（1:开，0:关）
    */
    private Boolean smsNotify;

    /**
    * 微信通知开关（1:开，0:关）
    */
    private Boolean wechatNotify;

    /**
    * 联系人通知间隔（分钟）
    */
    private Integer notifyInterval;

    /**
    * 配置创建时间
    */
    private LocalDateTime createTime;

    /**
    * 配置最后修改时间
    */
    private LocalDateTime updateTime;


}
