package com.secmon.secmonnotice.utils.ip;

import javax.servlet.http.HttpServletRequest;

/**
 * IP工具类，提供获取客户端真实IP地址的方法
 */
public class IpUtils {

    /**
     * 获取客户端真实IP地址
     * 考虑了代理服务器、负载均衡等场景下的IP传递问题
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        // 1. 从X-Forwarded-For头部获取（可能包含多个IP，逗号分隔）
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (isValidIp(xForwardedFor)) {
            // X-Forwarded-For格式：client, proxy1, proxy2... 取第一个有效IP
            String[] ips = xForwardedFor.split(",");
            for (String ip : ips) {
                if (isValidIp(ip.trim())) {
                    return ip.trim();
                }
            }
        }

        // 2. 从X-Real-IP头部获取（通常是最后一个代理服务器传递的客户端IP）
        String xRealIp = request.getHeader("X-Real-IP");
        if (isValidIp(xRealIp)) {
            return xRealIp;
        }

        // 3. 从Proxy-Client-IP头部获取（部分代理服务器使用）
        String proxyClientIp = request.getHeader("Proxy-Client-IP");
        if (isValidIp(proxyClientIp)) {
            return proxyClientIp;
        }

        // 4. 从WL-Proxy-Client-IP头部获取（WebLogic代理使用）
        String wlProxyClientIp = request.getHeader("WL-Proxy-Client-IP");
        if (isValidIp(wlProxyClientIp)) {
            return wlProxyClientIp;
        }

        // 5. 以上都获取不到时，使用request的remoteAddr（可能是代理服务器IP）
        String remoteAddr = request.getRemoteAddr();
        if (isValidIp(remoteAddr)) {
            return remoteAddr;
        }

        // 6. 作为最后的 fallback，返回未知IP标识
        return "unknown";
    }

    /**
     * 验证IP地址是否有效
     * 排除null、空字符串、"unknown"等无效值
     */
    private static boolean isValidIp(String ip) {
        return ip != null
                && !ip.isEmpty()
                && !"unknown".equalsIgnoreCase(ip)
                && ip.trim().length() > 0;
    }
}
