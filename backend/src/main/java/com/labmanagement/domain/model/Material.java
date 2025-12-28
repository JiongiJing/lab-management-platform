package com.labmanagement.domain.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.labmanagement.common.AuditInfo;
import com.labmanagement.common.SecurityLevel;
import com.labmanagement.domain.enums.MaterialStatus;
import com.labmanagement.domain.enums.MaterialType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 材料抽象基类（单表继承）
 * 所有科研材料的统一入口
 */
@Entity
@Table(name = "materials")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "material_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Paper.class, name = "PAPER"),
    @JsonSubTypes.Type(value = Project.class, name = "PROJECT"),
    @JsonSubTypes.Type(value = Patent.class, name = "PATENT"),
    @JsonSubTypes.Type(value = Equipment.class, name = "EQUIPMENT"),
    @JsonSubTypes.Type(value = Identity.class, name = "IDENTITY")
})
public abstract class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_type", nullable = false, length = 20, insertable = false, updatable = false)
    private MaterialType materialType;

    // 所属关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id", nullable = false)
    private Lab lab;

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialStatus status = MaterialStatus.DRAFT;

    // 安全级别
    @Embedded
    private SecurityLevel security;

    // 标签系统
    @Column(name = "tags", columnDefinition = "TEXT[]")
    private Set<String> tags = new HashSet<>();

    // AI相关预留字段
    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "ai_tags", columnDefinition = "TEXT[]")
    private Set<String> aiTags = new HashSet<>();

    // 审计信息
    @Embedded
    private AuditInfo auditInfo;

    // 版本乐观锁
    @Version
    @Column(name = "version")
    private Integer version = 1;

    // 关联附件（一对多）
    @OneToMany(mappedBy = "material", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Attachment> attachments = new ArrayList<>();

    // 关联经验总结（一对多）
    @OneToMany(mappedBy = "material", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Experience> experiences = new ArrayList<>();

    // 关联评论（一对多）
    @OneToMany(mappedBy = "material", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();

    // 协作者（通过关联表）
    @OneToMany(mappedBy = "material", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<MaterialCollaborator> collaborators = new ArrayList<>();

    /**
     * 获取材料类型
     */
    public abstract MaterialType getType();

    /**
     * 检查材料是否可编辑
     */
    public boolean isEditable() {
        return status.isEditable() && !security.isExpired();
    }

    /**
     * 检查用户是否有查看权限
     */
    public boolean canView(User user) {
        // 1. 检查用户是否属于同一个实验室
        if (!user.getLab().getId().equals(lab.getId())) {
            return false;
        }

        // 2. 检查安全级别
        if (!security.allowsAccess(user.getSecurityLevel())) {
            return false;
        }

        // 3. 检查是否是所有者或协作者
        if (owner.getId().equals(user.getId())) {
            return true;
        }

        return collaborators.stream()
            .anyMatch(c -> c.getUser().getId().equals(user.getId()) && c.canView());
    }

    /**
     * 检查用户是否有编辑权限
     */
    public boolean canEdit(User user) {
        if (!canView(user)) {
            return false;
        }

        // 所有者可以编辑
        if (owner.getId().equals(user.getId())) {
            return true;
        }

        // 协作者如果有编辑权限
        return collaborators.stream()
            .anyMatch(c -> c.getUser().getId().equals(user.getId()) && c.canEdit());
    }

    /**
     * 添加标签
     */
    public void addTag(String tag) {
        if (tags == null) {
            tags = new HashSet<>();
        }
        tags.add(tag);
    }

    /**
     * 移除标签
     */
    public void removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag);
        }
    }

    /**
     * 获取最新版本的特定类型附件
     */
    public Attachment getLatestAttachment(String attachmentType) {
        return attachments.stream()
            .filter(a -> a.getAttachmentType().name().equals(attachmentType))
            .filter(Attachment::isLatestVersion)
            .findFirst()
            .orElse(null);
    }

    /**
     * 获取所有最新版本附件
     */
    public List<Attachment> getAllLatestAttachments() {
        return attachments.stream()
            .filter(Attachment::isLatestVersion)
            .toList();
    }
}