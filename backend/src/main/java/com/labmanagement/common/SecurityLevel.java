package com.labmanagement.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 安全级别值对象
 */
@Embeddable
@Getter
@Setter
public class SecurityLevel {

    /**
     * 安全级别枚举
     */
    public enum Level {
        PUBLIC,         // 公开
        INTERNAL,       // 内部
        CONFIDENTIAL,   // 机密
        SECRET          // 绝密
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "security_level", nullable = false)
    private Level level = Level.INTERNAL;

    @Column(name = "encrypted")
    private boolean encrypted = false;

    @Column(name = "security_expiry_date")
    private LocalDateTime expiryDate;

    /**
     * 访问规则（JSON格式）
     */
    @Column(name = "access_rule", columnDefinition = "JSONB")
    private String accessRule;

    /**
     * 检查安全级别是否允许访问
     * @param userLevel 用户的安全级别
     * @return 是否允许访问
     */
    public boolean allowsAccess(Level userLevel) {
        // 用户级别必须大于等于资源级别才能访问
        return userLevel.ordinal() >= this.level.ordinal();
    }

    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        return expiryDate != null && LocalDateTime.now().isAfter(expiryDate);
    }

    /**
     * 是否需要特殊处理（加密或高安全级别）
     */
    public boolean requiresSpecialHandling() {
        return encrypted || level == Level.CONFIDENTIAL || level == Level.SECRET;
    }
}