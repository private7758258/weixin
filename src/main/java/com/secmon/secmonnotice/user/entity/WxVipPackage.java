package com.secmon.secmonnotice.user.entity;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
* 会员套餐表
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxVipPackage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 套餐ID
    */
    private Integer packageId;

    /**
    * 套餐名称
    */
    private String packageName;

    /**
    * 套餐编码
    */
    private String packageCode;

    /**
    * 会员等级：1=普通会员，2=高级会员
    */
    private Integer level;

    /**
    * 套餐价格(元)
    */
    private BigDecimal price;

    /**
    * 有效期(天)
    */
    private Integer durationDays;

    /**
    * 套餐描述
    */
    private String description;

    /**
    * 会员权益，JSON格式
    */
    private String rights;

    /**
    * 是否可用：1=可用，0=不可用
    */
    private Boolean isAvailable;

    /**
    * 排序号
    */
    private Integer sortOrder;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


}
