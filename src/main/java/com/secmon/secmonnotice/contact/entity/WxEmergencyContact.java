package com.secmon.secmonnotice.contact.entity;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 微信用户紧急联系人表
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxEmergencyContact implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 微信用户ID（关联wx_user表user_id）
    */
    private Long userId;

    /**
    * 联系人姓名
    */
    private String contactName;

    /**
    * 联系人手机号（脱敏存储，如138****5678）
    */
    private String contactPhone;

    /**
    * 与用户关系（如：家人/朋友/同事）
    */
    private String contactRelation;

    /**
    * 通知顺序
    */
    private Integer notifyOrder;

    /**
    * 联系人邮箱（非必填）
    */
    private String contactEmail;

    /**
    * 联系人备注（如：紧急情况优先联系）
    */
    private String contactRemark;

    /**
    * 是否默认联系人（1=是，0=否，一个用户仅1个默认）
    */
    private Boolean isDefault;

    /**
    * 状态（1=正常，0=已删除/禁用）
    */
    private Integer status;

    /**
    * 创建时间
    */
    private LocalDateTime createTime;

    /**
    * 更新时间
    */
    private LocalDateTime updateTime;


}
