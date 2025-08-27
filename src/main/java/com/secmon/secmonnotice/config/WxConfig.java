package com.secmon.secmonnotice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WxConfig {
    // 从配置文件读取
    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.appsecret}")
    private String appsecret;

    // getters
    public String getAppid() { return appid; }
    public String getAppsecret() { return appsecret; }
}
