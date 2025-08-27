package com.secmon.secmonnotice.login;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secmon.secmonnotice.config.WxConfig;
import com.secmon.secmonnotice.utils.http.HttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.Map;

@Service
public class WxPhoneService {
    @Autowired
    private WxConfig wxConfig;

    private ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 解密手机号并获取OpenID
     * @param wxLoginCode 前端的loginRes.code
     * @param phoneCode 前端的e.detail.code
     * @return Map包含手机号(phoneNumber)和OpenID(openid)
     */
    public Map<String, String> getPhoneAndOpenId(String wxLoginCode, String phoneCode) throws Exception {
        // 步骤1：用wxLoginCode获取session_key和openid
        Map<String, String> sessionInfo = getSessionKeyAndOpenId(wxLoginCode);
        String sessionKey = sessionInfo.get("sessionKey");
        String openid = sessionInfo.get("openid");

        // 步骤2：用phoneCode获取手机号
        String phoneNumber = getPhoneByCode(phoneCode, sessionKey);

        // 封装结果
        Map<String, String> result = new HashMap<>(2);
        result.put("phoneNumber", phoneNumber);
        result.put("openid", openid);
        return result;
    }

    /**
     * 获取session_key和openid
     * @return Map包含sessionKey和openid
     */
    private Map<String, String> getSessionKeyAndOpenId(String wxLoginCode) throws Exception {
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                wxConfig.getAppid(),
                wxConfig.getAppsecret(),
                wxLoginCode
        );

        String result = HttpUtil.doGet(url);
        JsonNode jsonNode = objectMapper.readTree(result);

        // 处理错误
        if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
            throw new RuntimeException("获取session_key和openid失败：" + jsonNode.get("errmsg").asText());
        }

        // 提取session_key和openid
        Map<String, String> sessionInfo = new HashMap<>(2);
        sessionInfo.put("sessionKey", jsonNode.get("session_key").asText());
        sessionInfo.put("openid", jsonNode.get("openid").asText());

        return sessionInfo;
    }

    /**
     * 用phoneCode获取手机号（微信新接口，直接返回明文）
     */
    private String getPhoneByCode(String phoneCode, String sessionKey) throws Exception {
        // 获取access_token
        String accessToken = getAccessToken();

        // 调用获取手机号接口
        String url = String.format(
                "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=%s",
                accessToken
        );

        // 发送POST请求
        java.net.URL obj = new java.net.URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setDoOutput(true);

        // 发送请求体
        String postData = "{\"code\":\"" + phoneCode + "\"}";
        con.getOutputStream().write(postData.getBytes("UTF-8"));

        // 读取响应
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuffer response = new StringBuffer();
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        // 解析响应
        JsonNode jsonNode = objectMapper.readTree(response.toString());
        if (jsonNode.get("errcode").asInt() != 0) {
            throw new RuntimeException("获取手机号失败：" + jsonNode.get("errmsg").asText());
        }

        // 返回明文手机号
        return jsonNode.get("phone_info").get("phoneNumber").asText();
    }

    /**
     * 获取access_token（用于调用getuserphonenumber接口）
     */
    private String getAccessToken() throws Exception {
        String url = String.format(
                "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
                wxConfig.getAppid(),
                wxConfig.getAppsecret()
        );

        String result = HttpUtil.doGet(url);
        JsonNode jsonNode = objectMapper.readTree(result);

        if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
            throw new RuntimeException("获取access_token失败：" + jsonNode.get("errmsg").asText());
        }

        return jsonNode.get("access_token").asText();
    }
}

