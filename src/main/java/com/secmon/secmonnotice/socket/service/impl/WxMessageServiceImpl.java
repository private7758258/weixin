package com.secmon.secmonnotice.socket.service.impl;

import com.secmon.secmonnotice.notice.entity.WxPageNotice;
import com.secmon.secmonnotice.user.entity.WxUser;
import com.secmon.secmonnotice.user.service.IWxUserService;
import org.json.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secmon.secmonnotice.notice.service.IWxPageNoticeService;
import com.secmon.secmonnotice.socket.service.WxMessageService;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 微信消息服务实现类
 */
@Service
public class WxMessageServiceImpl implements WxMessageService {

    @Value("${wechat.appid}")
    private String appId;

    @Value("${wechat.appsecret}")
    private String appSecret;

    @Value("${wechat.template-id}")
    private String templateId;

    @Resource
    private IWxPageNoticeService wxPageNoticeService;

    @Resource
    private IWxUserService userService;

    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private String accessToken;
    private long tokenExpireTime;  // token过期时间

    public WxMessageServiceImpl() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public synchronized String getAccessToken() {
        // 检查token是否过期，提前200秒刷新
        if (accessToken == null || System.currentTimeMillis() > tokenExpireTime - 200000) {
            String url = String.format(
                "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
                appId, appSecret
            );

            try {
                Request request = new Request.Builder().url(url).build();
                Response response = client.newCall(request).execute();

                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonNode = objectMapper.readTree(response.body().string());
                    accessToken = jsonNode.get("access_token").asText();
                    int expiresIn = jsonNode.get("expires_in").asInt();
                    tokenExpireTime = System.currentTimeMillis() + expiresIn * 1000L;
                    System.out.println("获取access_token成功");
                } else {
                    System.err.println("获取access_token失败");
                    accessToken = null;
                }
            } catch (IOException e) {
                System.err.println("获取access_token异常: " + e.getMessage());
                accessToken = null;
            }
        }
        return accessToken;
    }

    @Override
    public boolean sendSubscribeMessage(String openid, String content) {
        String accessToken = getAccessToken();
        if (accessToken == null) {
            return false;
        }

        String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" + accessToken;

        // 构建消息内容
        Map<String, Object> message = new HashMap<>();
//        message.put("touser", openid);
        message.put("touser", "o42mq7crmOxwt0u2kn0gRMw09wAo");
        message.put("template_id", templateId);
        message.put("page", "pages/test-alarm/test-alarm");

        // 模板数据，根据实际模板字段调整
        Map<String, Map<String, String>> data = new HashMap<>();

        // 1. 宠物名称（对应模板中的{{name1.DATA}}）
        Map<String, String> name1 = new HashMap<>();
        // 确保宠物名称不为空，这里做个兜底处理
        name1.put("value",  "未知宠物");
        data.put("name1", name1);

        // 2. 备注（对应模板中的{{thing3.DATA}}）
        Map<String, String> thing3 = new HashMap<>();
        // 确保备注不为空，提供默认值
        thing3.put("value",  content);
        data.put("thing3", thing3);

        // 如果模板中还有其他字段，按照上面的格式继续添加
        // 例如如果有时间字段：
        // Map<String, String> time2 = new HashMap<>();
        // time2.put("value", getCurrentTime());
        // data.put("time2", time2);

        message.put("data", data);

        try {
            String json = objectMapper.writeValueAsString(message);
            RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));
            Request request = new Request.Builder().url(url).post(body).build();
            Response response = client.newCall(request).execute();

            if (response.isSuccessful() && response.body() != null) {
                String result = response.body().string();
                System.out.println("订阅消息发送结果: " + result);
                // 解析JSON
                JSONObject jsonObj = new JSONObject(result);

                // 获取errcode并判断
                int errcode = jsonObj.getInt("errcode");
                if (errcode == 0) {
                    WxUser wxUser = new WxUser();
                    wxUser.setOpenid(openid);
                    WxUser user = userService.selectUser(wxUser);
                    WxPageNotice entity = new WxPageNotice();
                    entity.setUserId(user.getUserId());
                    WxPageNotice pageNotice = wxPageNoticeService.getWxPageNotice(entity);
                    pageNotice.setSubscribeAdd(pageNotice.getSubscribeAdd() + 1);
                    pageNotice.setSubscribeOnce(false);
                    pageNotice.setUserId(user.getUserId());
                    wxPageNoticeService.updateById(pageNotice);
                    System.out.println("errcode为0，操作成功");
                } else {
                    System.out.println("errcode不为0，操作失败");
                }
//                wxPageNoticeService.updateById()
                return result.contains("\"errcode\":0");
            }
        } catch (IOException e) {
            System.err.println("发送订阅消息异常: " + e.getMessage());
        }
        return false;
    }

    // 获取当前时间字符串
    private String getCurrentTime() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
    }
}
