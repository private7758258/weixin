package com.secmon.secmonnotice.houseAddress.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
* 用户房屋地址信息表（存储用户关联的小区住房详细信息）
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxUserHouseAddress implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 关联用户ID（与用户表user.id关联）
     */
    private Long id;

    /**
    * 关联用户ID（与用户表user.id关联）
    */
    private Long userId;

    /**
    * 小区名称
    */
    private String name;

    /**
    * 详细地址（地图选择后自动填充，如：XX市XX区XX路）
    */
    private String address;

    /**
    * 楼栋号（如：1号楼、A栋）
    */
    private String building;

    /**
    * 单元号（如：1单元、东单元）
    */
    private String unit;

    /**
    * 门牌号（如：101、2302）
    */
    private String room;

    /**
    * 物业名称（修正原字段名propertyNama为规范的property_name）
    */
    private String propertyName;

    /**
    * 物业电话（修正原字段名propertyTell为规范的property_tel）
    */
    private String propertyTel;

    /**
    * 经度（地图坐标，保留6位小数，精度满足日常定位）
    */
    private BigDecimal longitude;

    /**
    * 纬度（地图坐标，保留6位小数）
    */
    private BigDecimal latitude;

    /**
    * 是否默认地址（1：是默认地址，0：非默认，用户可设一个默认地址）
    */
    private Integer isDefault;

    /**
    * 地址状态（1：正常可用，0：已删除/停用，逻辑删除）
    */
    private Integer status;
    /**
     * 创建时间：JSON序列化时格式化为"yyyy-MM-dd HH:mm:ss"
     */
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",  // 格式化模式
            timezone = "GMT+8"               // 时区（重要，避免时区偏移导致时间错误）
    )
    private LocalDateTime createTime;
    /**
     * 创建时间：JSON序列化时格式化为"yyyy-MM-dd HH:mm:ss"
     */
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",  // 格式化模式
            timezone = "GMT+8"               // 时区（重要，避免时区偏移导致时间错误）
    )
    private LocalDateTime updateTime;


}
