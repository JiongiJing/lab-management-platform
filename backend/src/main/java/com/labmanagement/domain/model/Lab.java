package com.labmanagement.domain.model;

import com.labmanagement.common.AuditInfo;
import com.labmanagement.domain.enums.LabStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 实验室/课题组实体
 */
@Entity
@Table(name = "labs")
@Getter
@Setter
public class Lab {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 200)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // 联系信息
    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    // 配置（JSONB）
    @Column(name = "settings", columnDefinition = "JSONB")
    private String settings = """
        {
            "allow_external_collaboration": false,
            "default_material_security_level": "INTERNAL",
            "retention_policy": {"paper": 10, "project": 15},
            "ai_features_enabled": true
        }
        """;

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private LabStatus status = LabStatus.ACTIVE;

    // 审计信息
    @Embedded
    private AuditInfo auditInfo;

    // 关联用户（一对多）
    @OneToMany(mappedBy = "lab", fetch = FetchType.LAZY)
    private Set<User> members = new HashSet<>();

    /**
     * 检查实验室是否活跃
     */
    public boolean isActive() {
        return status == LabStatus.ACTIVE;
    }

    /**
     * 获取配置值
     */
    public String getSetting(String key) {
        // 简化的JSON解析，实际项目中可以使用Jackson
        if (key.equals("allow_external_collaboration")) {
            return settings.contains("\"allow_external_collaboration\": true") ? "true" : "false";
        }
        // 实际实现应该使用JSON解析库
        return null;
    }

    /**
     * 更新配置
     */
    public void updateSetting(String key, String value) {
        // 简化的JSON更新，实际项目中应该使用JSON库
        // 这里只是示例
        if (key.equals("allow_external_collaboration")) {
            if ("true".equals(value)) {
                settings = settings.replace(
                    "\"allow_external_collaboration\": false",
                    "\"allow_external_collaboration\": true"
                );
            } else {
                settings = settings.replace(
                    "\"allow_external_collaboration\": true",
                    "\"allow_external_collaboration\": false"
                );
            }
        }
    }
}