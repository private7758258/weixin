package com.secmon.secmonnotice.user.entity;


import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
* 意见箱
*
* @author
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WxOpinion implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 意见内容
    */
    private String opinionText;

    /**
    * 联系电话
    */
    private String tell;

    private Integer userId;

    private LocalDateTime createTime;


}
