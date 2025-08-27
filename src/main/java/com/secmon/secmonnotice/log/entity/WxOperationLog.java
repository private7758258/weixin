package com.secmon.secmonnotice.log.entity;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 用户操作日志表
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxOperationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long logId;

    private String phone;

    private String action;

    private String target;

    private LocalDateTime createTime;

    private String ipAddress;


}
