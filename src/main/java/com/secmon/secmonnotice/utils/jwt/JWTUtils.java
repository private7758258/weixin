package com.secmon.secmonnotice.utils.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Calendar;
import java.util.Map;

public class JWTUtils {

    private static final String SIGNATURE = "nfw&8534';/#njYdwNJKDW10!`";

    /**
     * 生成token
     * @param map 传入payload
     * @return
     */
    public static String getToken(Map<String, String> map) {
        JWTCreator.Builder builder = JWT.create();
        map.forEach((k, v) -> {
            builder.withClaim(k, v); // 添加自定义 claims
        });

        // 设置 7 天后过期
        Calendar instance = Calendar.getInstance();
        instance.add(Calendar.DATE, 1800); // 7 天后过期
        builder.withExpiresAt(instance.getTime());

        // 签名并返回 token
        return builder.sign(Algorithm.HMAC256(SIGNATURE)).toString();
    }


    /**
     * 验证token
     * @param token
     */
    public static void verify(String token) {
        JWT.require(Algorithm.HMAC256(SIGNATURE)).build().verify(token);
    }

    /**
     * 从 Token 中获取指定 Claim 的值
     */
    public static String getClaim(String token, String claimName) {
        DecodedJWT decodedJWT = getToken(token);
        return decodedJWT.getClaim(claimName).asString(); // 返回 String 类型的 Claim
    }

    /**
     * 获取Token中的payload
     * @param token
     * @return
     */
    public static DecodedJWT getToken(String token) {
        return JWT.require(Algorithm.HMAC256(SIGNATURE)).build().verify(token);
    }

}

