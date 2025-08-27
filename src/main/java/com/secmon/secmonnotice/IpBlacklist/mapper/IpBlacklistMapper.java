package com.secmon.secmonnotice.IpBlacklist.mapper;

import com.secmon.secmonnotice.IpBlacklist.entity.IpBlacklist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Optional;

@Mapper
public interface IpBlacklistMapper {

    /**
     * 根据IP地址查询黑名单记录
     * @param ipAddress IP地址
     * @return 黑名单记录
     */
    Optional<IpBlacklist> findByIpAddress(@Param("ipAddress") String ipAddress);

    /**
     * 新增黑名单记录
     * @param blacklist 黑名单对象
     */
    void insert(IpBlacklist blacklist);

    /**
     * 更新黑名单记录
     * @param blacklist 黑名单对象
     */
    void update(IpBlacklist blacklist);

    /**
     * 增加拦截数据包计数
     * @param ipAddress IP地址
     */
    void incrementDroppedPackets(@Param("ipAddress") String ipAddress);

    /**
     * 清理过期的黑名单记录（将状态设为无效）
     */
    void cleanExpiredBlacklist();
}
