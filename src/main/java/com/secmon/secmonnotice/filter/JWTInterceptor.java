package com.secmon.secmonnotice.filter;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secmon.secmonnotice.IpBlacklist.service.IpBlacklistService;
import com.secmon.secmonnotice.log.entity.WxOperationLog;
import com.secmon.secmonnotice.log.service.IWxOperationLogService;
import com.secmon.secmonnotice.utils.ip.IpUtils;
import com.secmon.secmonnotice.utils.jwt.JWTUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;


/**
 *
 * JWT验证拦截器
 */
@Component
public class JWTInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(JWTInterceptor.class);

    @Resource
    private IWxOperationLogService logService;

    @Resource
    private IpBlacklistService ipBlacklistService;


    // 不需要拦截的路径（如登录、注册接口）
    private static final String[] EXCLUDE_PATHS = {"/wx/login", "/wx/register", "/swagger-ui/**","/ws"};

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String ip = IpUtils.getClientIpAddress(request); // 使用工具类获取IP
        String uri = request.getRequestURI();
        logger.info("收到请求 - IP: {}, URI: {}", ip, uri);

        // 1. 检查是否为无需拦截的路径
        if (isExcludedPath(uri)) {
            logger.debug("路径 {} 无需拦截，直接放行", uri);
            return true;
        }

        // 2. 先检查IP是否已在黑名单中
//        if (ipBlacklistService.isBlacklisted(ip)) {
//            ipBlacklistService.incrementDroppedPackets(ip); // 增加拦截计数
//            logger.warn("IP {} 在黑名单中，拦截请求 - URI: {}", ip, uri);
//            handleForbidden(response, "IP已被限制访问，请联系管理员");
//            return false;
//        }

        // 3. 检查请求频率是否超限
        if (ipBlacklistService.isRequestFrequencyExceeded(ip, uri)) {
            // 临时封禁24小时（可根据业务调整）
            String key = "rate_limit:" + ip + ":" + uri;
            LocalDateTime expireTime = LocalDateTime.now().plusDays(1);
            ipBlacklistService.addToBlacklist(ip, "访问 " + uri + " 频率超限（1分钟内请求过多）",
                    expireTime.toInstant(ZoneOffset.of("+8")));
            logger.warn("IP {} 请求频率超限，已临时封禁 - URI: {}", ip, uri);
            handleForbidden(response, "请求过于频繁，IP已临时封禁24小时");
            return false;
        }

        // 4. JWT令牌验证（通过黑名单和频率检查后再验证，减少无效计算）
        String token = request.getHeader("token");
        if (token == null || token.trim().isEmpty()) {
            logger.warn("IP {} 未携带token - URI: {}", ip, uri);
            handleErrorResponse(response, "请先登录（缺少token）");
            return false;
        }

        try {
            // 验证令牌并获取用户信息
            JWTUtils.verify(token);
            String userId = JWTUtils.getClaim(token, "userId"); // 解密用户ID
            String phone = JWTUtils.getClaim(token, "phone"); // 解密手机号
            if (userId != null) {
                request.setAttribute("currentUserId", userId); // key建议统一规范，如"currentUserId"
                request.setAttribute("currentUserPhone", phone); // key建议统一规范，如"currentUserId"
            }
            // 记录操作日志（仅记录正常请求）
            WxOperationLog log = new WxOperationLog();
            log.setCreateTime(LocalDateTime.now());
            log.setIpAddress(ip);
            log.setPhone(phone);
            log.setAction(uri);
            logService.save(log);

            logger.info("IP {} 验证通过，放行请求 - URI: {}", ip, uri);
            return true;

        } catch (SignatureVerificationException e) {
            logger.error("IP {} token签名无效 - URI: {}", ip, uri, e);
            handleErrorResponse(response, "无效签名");
        } catch (TokenExpiredException e) {
            logger.error("IP {} token已过期 - URI: {}", ip, uri, e);
            handleErrorResponse(response, "token已过期，请重新登录");
        } catch (AlgorithmMismatchException e) {
            logger.error("IP {} token算法不一致 - URI: {}", ip, uri, e);
            handleErrorResponse(response, "token验证失败");
        } catch (Exception e) {
            logger.error("IP {} token验证异常 - URI: {}", ip, uri, e);
            handleErrorResponse(response, "登录状态异常，请重新登录");
        }

        // 所有验证失败均拦截
        return false;
    }

    /**
     * 判断当前路径是否需要排除拦截
     */
    private boolean isExcludedPath(String uri) {
        for (String exclude : EXCLUDE_PATHS) {
            if (uri.startsWith(exclude)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 处理403禁止访问响应（黑名单/频率超限）
     */
    private void handleForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        writeJsonResponse(response, false, 403, message);
    }

    /**
     * 处理其他错误响应（如token问题）
     */
    private void handleErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 未授权状态码
        writeJsonResponse(response, false, 401, message);
    }

    /**
     * 统一JSON响应写入
     */
    private void writeJsonResponse(HttpServletResponse response, boolean success, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>(4);
        result.put("success", success);
        result.put("code", code);
        result.put("message", message);
        result.put("timestamp", System.currentTimeMillis());

        try (PrintWriter writer = response.getWriter()) {
            writer.write(new ObjectMapper().writeValueAsString(result));
            writer.flush();
        }
    }

    // 引入之前定义的escapeJson方法（如果需要更复杂的转义）
    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\"", "\\\"")
                .replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }


}
