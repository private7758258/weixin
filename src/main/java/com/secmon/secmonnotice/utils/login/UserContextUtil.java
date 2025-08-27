package com.secmon.secmonnotice.utils.login;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

/**
 * 用户上下文工具类，用于获取当前登录用户信息
 */
public class UserContextUtil {


    /**
     * 获取当前登录用户的userId
     * @return 用户ID
     * @throws RuntimeException 当无法获取userId时抛出
     */
    public static Long getCurrentUserId() {
        // 1. 获取当前请求对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new RuntimeException("获取请求上下文失败，可能是非Web环境调用");
        }
        HttpServletRequest request = attributes.getRequest();

        // 2. 从请求属性中获取userId
        Object userIdObj = request.getAttribute("currentUserId");
        if (userIdObj == null) {
            throw new RuntimeException("未获取到用户ID，请先登录");
        }

        // 3. 转换为Long类型（根据实际类型调整，若为String则直接强转）
        try {
            return Long.valueOf(userIdObj.toString());
        } catch (NumberFormatException e) {
            throw new RuntimeException("用户ID格式错误", e);
        }
    }

    /**
     * 获取当前登录用户的手机号（扩展方法）
     */
    public static String getCurrentUserPhone() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new RuntimeException("获取请求上下文失败");
        }
        HttpServletRequest request = attributes.getRequest();
        Object phoneObj = request.getAttribute("currentUserPhone");
        if (phoneObj == null) {
            throw new RuntimeException("未获取到用户手机号");
        }
        return phoneObj.toString();
    }
}
