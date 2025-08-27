package com.secmon.secmonnotice.IpBlacklist.service;

import java.time.Instant;
import java.util.Optional;

public interface IpBlacklistService {
    /**
     * 检查IP是否在黑名单中
     */
    boolean isBlacklisted(String ipAddress);

    /**
     * 将IP加入黑名单
     */
    void addToBlacklist(String ipAddress, String reason, Instant expiresAt);

    /**
     * 从黑名单中移除IP
     */
    void removeFromBlacklist(String ipAddress);

    /**
     * 更新IP被拦截的数据包数量
     */
    void incrementDroppedPackets(String ipAddress);

    /**
     * 检查IP的请求频率是否超过限制
     */
    boolean isRequestFrequencyExceeded(String ipAddress, String requestUri);
}
