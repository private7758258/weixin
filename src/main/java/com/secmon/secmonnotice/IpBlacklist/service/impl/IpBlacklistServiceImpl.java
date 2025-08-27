package com.secmon.secmonnotice.IpBlacklist.service.impl;

import com.secmon.secmonnotice.IpBlacklist.entity.IpBlacklist;
import com.secmon.secmonnotice.IpBlacklist.mapper.IpBlacklistMapper;
import com.secmon.secmonnotice.IpBlacklist.service.IpBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class IpBlacklistServiceImpl implements IpBlacklistService {

    @Autowired
    private IpBlacklistMapper ipBlacklistMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 频率限制配置 - 可以配置在配置文件中
    private static final int MAX_REQUESTS = 100; // 最大请求数
    private static final int TIME_WINDOW = 60; // 时间窗口(秒)

    @Override
    public boolean isBlacklisted(String ipAddress) {
        // 先查缓存，再查数据库
        Boolean cached = (Boolean) redisTemplate.opsForValue().get("blacklist:" + ipAddress);
        if (cached != null) {
            return cached;
        }

        // 数据库查询
        Optional<IpBlacklist> blacklist = ipBlacklistMapper.findByIpAddress(ipAddress);
        boolean isBlack = blacklist.isPresent() && blacklist.get().getStatus() == 1;

        // 缓存结果
        redisTemplate.opsForValue().set("blacklist:" + ipAddress, isBlack, 5, TimeUnit.MINUTES);
        return isBlack;
    }



    // 新增重载方法实现：支持过期时间
    @Override
    public void addToBlacklist(String ipAddress, String reason, Instant expiresAt) {
        // 检查是否已在黑名单
        Optional<IpBlacklist> existing = ipBlacklistMapper.findByIpAddress(ipAddress);
        IpBlacklist blacklist;

        if (existing.isPresent()) {
            // 更新现有记录
            blacklist = existing.get();
            blacklist.setStatus(1); // 设为有效
            blacklist.setUpdateTime(new Date());
        } else {
            // 创建新记录
            blacklist = new IpBlacklist();
            blacklist.setIpAddress(ipAddress);
            blacklist.setCreateTime(new Date());
            blacklist.setDroppedPackets(0);
        }

        // 设置公共属性
        blacklist.setReason(reason);
        // 将Instant转换为Date（如果不为null）
        blacklist.setExpiresAt(expiresAt != null ? Date.from(expiresAt) : null);

        // 保存到数据库
        if (existing.isPresent()) {
            ipBlacklistMapper.update(blacklist);
        } else {
            ipBlacklistMapper.insert(blacklist);
        }

        // 更新缓存（如果有过期时间，缓存也设置相同的过期时间）
        String cacheKey = "blacklist:" + ipAddress;
        if (expiresAt != null) {
            // 计算缓存过期时间（秒）
            long expireSeconds = Instant.now().until(expiresAt, java.time.temporal.ChronoUnit.SECONDS);
            redisTemplate.opsForValue().set(cacheKey, true, expireSeconds, TimeUnit.SECONDS);
        } else {
            // 永久封禁：缓存设置较长时间（如7天），定期刷新
            redisTemplate.opsForValue().set(cacheKey, true, 7, TimeUnit.DAYS);
        }
    }

    @Override
    public void  removeFromBlacklist(String ipAddress) {
        // 更新数据库中IP黑名单状态
        Optional<IpBlacklist> existing = ipBlacklistMapper.findByIpAddress(ipAddress);
        existing.ifPresent(blacklist -> {
            blacklist.setStatus(0); // 0表示解除黑名单
            blacklist.setUpdateTime(new java.util.Date());
            ipBlacklistMapper.update(blacklist);
        });

        // 清除该IP的黑名单缓存
        String blacklistKey = "blacklist:" + ipAddress;
        Boolean isDeleted = redisTemplate.delete(blacklistKey);

        // 清除该IP的所有限流计数，允许重新开始计数
        String rateLimitPattern = "rate_limit:" + ipAddress + ":*";
        clearKeysByPattern(rateLimitPattern);

        // 打印操作结果
        if (isDeleted != null && isDeleted) {
            System.out.println("IP已解除黑名单并清除缓存：" + ipAddress);
        } else {
            System.out.println("IP黑名单缓存不存在或已清除：" + ipAddress);
        }
    }

    @Override
    public void incrementDroppedPackets(String ipAddress) {
        ipBlacklistMapper.incrementDroppedPackets(ipAddress);
    }

    @Override
    public boolean isRequestFrequencyExceeded(String ipAddress, String requestUri) {
        // 使用Redis实现滑动窗口限流
        String key = "rate_limit:" + ipAddress + ":" + requestUri;

        // 自增并设置过期时间
        Long count = redisTemplate.opsForValue().increment(key, 1);
        if (count != null && count == 1) {
            redisTemplate.expire(key, TIME_WINDOW, TimeUnit.SECONDS);
        }

        return count != null && count > MAX_REQUESTS;
    }

    /**
     * 根据模式清除Redis键（用于清除该IP的所有限流计数）
     * @param pattern 键模式
     */
    private void clearKeysByPattern(String pattern) {
        try {
            redisTemplate.delete(redisTemplate.keys(pattern));
        } catch (Exception e) {
            System.err.println("清除限流缓存失败：" + e.getMessage());
        }
    }

}
