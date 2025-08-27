package com.secmon.secmonnotice.notice.entity;


import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
*
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxPageNotice implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 声音告警
    */
    private Boolean soundAlarm;

    /**
    * 订阅号长提醒
    */
    private Boolean subscribeLong;

    /**
     * 订阅号一次提醒
     */
    private Boolean subscribeOnce;

    /**
     * 订阅号一次提醒
     */
    private Integer subscribeAdd;

    /**
    * 自动拨号
    */
    private Boolean autoDial;

    private Integer userId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


}
