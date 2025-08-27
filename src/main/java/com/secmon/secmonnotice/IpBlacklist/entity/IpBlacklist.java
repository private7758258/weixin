package com.secmon.secmonnotice.IpBlacklist.entity;

import java.util.Date;

public class IpBlacklist {
    private Integer id;
    private String ipAddress;
    private Integer status;
    private String reason;
    private Date createTime;
    private Date updateTime;
    private Date expiresAt;
    private Integer droppedPackets;

    // 无参构造函数
    public IpBlacklist() {
    }

    // getter和setter方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Date expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Integer getDroppedPackets() {
        return droppedPackets;
    }

    public void setDroppedPackets(Integer droppedPackets) {
        this.droppedPackets = droppedPackets;
    }

    @Override
    public String toString() {
        return "IpBlacklist{" +
                "id=" + id +
                ", ipAddress='" + ipAddress + '\'' +
                ", status=" + status +
                ", reason='" + reason + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", expiresAt=" + expiresAt +
                ", droppedPackets=" + droppedPackets +
                '}';
    }
}
