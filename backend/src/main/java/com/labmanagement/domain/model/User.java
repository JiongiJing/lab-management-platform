package com.labmanagement.domain.model;

import com.labmanagement.common.AuditInfo;
import com.labmanagement.common.SecurityLevel;
import com.labmanagement.domain.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 用户实体
 */
@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @Column(name = "email", unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    // 所属实验室
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id", nullable = false)
    private Lab lab;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "position", length = 50)
    private String position;

    // 认证信息
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "password_salt", nullable = false, length = 50)
    private String passwordSalt;

    @Column(name = "mfa_enabled")
    private boolean mfaEnabled = false;

    @Column(name = "mfa_secret", length = 100)
    private String mfaSecret;

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    // 个人信息（JSONB）
    @Column(name = "profile", columnDefinition = "JSONB")
    private String profile = "{}";

    // 审计信息
    @Embedded
    private AuditInfo auditInfo;

    // 关联角色（多对多）
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    /**
     * 检查用户是否活跃
     */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    /**
     * 检查用户是否被锁定
     */
    public boolean isLocked() {
        return lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil);
    }

    /**
     * 锁定用户账户
     */
    public void lockAccount(int minutes) {
        this.lockedUntil = LocalDateTime.now().plusMinutes(minutes);
        this.status = UserStatus.SUSPENDED;
    }

    /**
     * 解锁用户账户
     */
    public void unlockAccount() {
        this.lockedUntil = null;
        this.failedLoginAttempts = 0;
        this.status = UserStatus.ACTIVE;
    }

    /**
     * 记录登录失败
     */
    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            lockAccount(30); // 失败5次锁定30分钟
        }
    }

    /**
     * 记录成功登录
     */
    public void recordSuccessfulLogin() {
        this.lastLoginAt = LocalDateTime.now();
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
    }

    /**
     * 检查用户是否有特定角色
     */
    public boolean hasRole(String roleName) {
        return roles.stream().anyMatch(role -> role.getName().equals(roleName));
    }

    /**
     * 检查用户是否有特定权限
     */
    public boolean hasPermission(String permissionCode) {
        return roles.stream()
            .flatMap(role -> role.getPermissions().stream())
            .anyMatch(permission -> permission.getCode().equals(permissionCode));
    }

    /**
     * 获取用户的安全级别
     * 默认根据用户角色决定安全级别
     */
    public SecurityLevel.Level getSecurityLevel() {
        // 默认实现：根据用户角色返回安全级别
        // 管理员有最高权限，普通用户有内部权限
        if (hasRole("ADMIN") || hasRole("LAB_MANAGER")) {
            return SecurityLevel.Level.SECRET;
        } else if (hasRole("RESEARCHER") || hasRole("PROFESSOR")) {
            return SecurityLevel.Level.CONFIDENTIAL;
        } else {
            return SecurityLevel.Level.INTERNAL;
        }
    }
}