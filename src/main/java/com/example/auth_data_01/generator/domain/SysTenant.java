package com.example.auth_data_01.generator.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 租户信息表
 * @TableName sys_tenant
 */
@TableName(value ="sys_tenant")
@Data
public class SysTenant {
    /**
     * 租户主键ID
     */
    @TableId
    private Long tenantId;

    /**
     * 租户名称
     */
    private String tenantName;

    /**
     * 状态 0-正常 1-冻结 2-过期
     */
    private Integer status;

    /**
     * 服务过期时间
     */
    private Date expireTime;

    /**
     * 最大允许用户数 0-不限制
     */
    private Integer accountCount;

    /**
     * CPU资源配额(%)
     */
    private Integer quotaCpu;

    /**
     * 内存资源配额(MB)
     */
    private Integer quotaMemory;

    /**
     * 存储资源配额(GB)
     */
    private Long quotaStorage;

    /**
     * 逻辑删除 0-否 1-是
     */
    private Integer delFlag;

    /**
     * 创建时间
     */
    private Date createTime;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        SysTenant other = (SysTenant) that;
        return (this.getTenantId() == null ? other.getTenantId() == null : this.getTenantId().equals(other.getTenantId()))
            && (this.getTenantName() == null ? other.getTenantName() == null : this.getTenantName().equals(other.getTenantName()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getExpireTime() == null ? other.getExpireTime() == null : this.getExpireTime().equals(other.getExpireTime()))
            && (this.getAccountCount() == null ? other.getAccountCount() == null : this.getAccountCount().equals(other.getAccountCount()))
            && (this.getQuotaCpu() == null ? other.getQuotaCpu() == null : this.getQuotaCpu().equals(other.getQuotaCpu()))
            && (this.getQuotaMemory() == null ? other.getQuotaMemory() == null : this.getQuotaMemory().equals(other.getQuotaMemory()))
            && (this.getQuotaStorage() == null ? other.getQuotaStorage() == null : this.getQuotaStorage().equals(other.getQuotaStorage()))
            && (this.getDelFlag() == null ? other.getDelFlag() == null : this.getDelFlag().equals(other.getDelFlag()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getTenantId() == null) ? 0 : getTenantId().hashCode());
        result = prime * result + ((getTenantName() == null) ? 0 : getTenantName().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getExpireTime() == null) ? 0 : getExpireTime().hashCode());
        result = prime * result + ((getAccountCount() == null) ? 0 : getAccountCount().hashCode());
        result = prime * result + ((getQuotaCpu() == null) ? 0 : getQuotaCpu().hashCode());
        result = prime * result + ((getQuotaMemory() == null) ? 0 : getQuotaMemory().hashCode());
        result = prime * result + ((getQuotaStorage() == null) ? 0 : getQuotaStorage().hashCode());
        result = prime * result + ((getDelFlag() == null) ? 0 : getDelFlag().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", tenantId=").append(tenantId);
        sb.append(", tenantName=").append(tenantName);
        sb.append(", status=").append(status);
        sb.append(", expireTime=").append(expireTime);
        sb.append(", accountCount=").append(accountCount);
        sb.append(", quotaCpu=").append(quotaCpu);
        sb.append(", quotaMemory=").append(quotaMemory);
        sb.append(", quotaStorage=").append(quotaStorage);
        sb.append(", delFlag=").append(delFlag);
        sb.append(", createTime=").append(createTime);
        sb.append("]");
        return sb.toString();
    }
}