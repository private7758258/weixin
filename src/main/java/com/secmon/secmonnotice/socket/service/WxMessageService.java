package com.secmon.secmonnotice.socket.service;

/**
 * 微信消息服务接口
 */
public interface WxMessageService {
    /**
     * 发送订阅消息
     * @param openid 用户标识
     * @param content 消息内容
     * @return 是否发送成功
     */
    boolean sendSubscribeMessage(String openid, String content);

    /**
     * 获取微信接口调用凭证
     * @return access_token
     */
    String getAccessToken();
}
