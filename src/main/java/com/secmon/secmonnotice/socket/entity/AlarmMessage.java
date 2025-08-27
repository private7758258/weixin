package com.secmon.secmonnotice.socket.entity;

import lombok.Data;

/**
 * 告警消息模型
 */
@Data
public class AlarmMessage {
    private String openid;    // 接收消息的用户ID
    private String content;   // 告警内容
}
