package com.labmanagement.domain.model;

import com.labmanagement.common.AuditInfo;
import com.labmanagement.common.SecurityLevel;
import com.labmanagement.domain.enums.AttachmentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 附件实体
 * 独立的文件管理系统，支持多版本、多类型挂载
 */
@Entity
@Table(name = "attachments")
@Getter
@Setter
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // 关联材料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    // 文件信息
    @Column(name = "name", nullable = false, length = 500)
    private String name;

    @Column(name = "original_name", nullable = false, length = 500)
    private String originalName;

    @Column(name = "storage_key", nullable = false, length = 1000)
    private String storageKey;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    // 版本控制
    @Column(name = "version", nullable = false)
    private Integer version = 1;

    @Column(name = "version_note", columnDefinition = "TEXT")
    private String versionNote;

    @Column(name = "is_latest_version", nullable = false)
    private Boolean isLatestVersion = true;

    // 附件类型
    @Enumerated(EnumType.STRING)
    @Column(name = "attachment_type", nullable = false, length = 30)
    private AttachmentType attachmentType = AttachmentType.OTHER;

    // 元数据（JSONB）
    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadata = "{}";

    // 安全级别（可继承或覆盖材料的安全级别）
    @Embedded
    private SecurityLevel security;

    // 预览相关
    @Column(name = "thumbnail_key", length = 1000)
    private String thumbnailKey;

    @Column(name = "preview_key", length = 1000)
    private String previewKey;

    @Column(name = "preview_generated")
    private Boolean previewGenerated = false;

    // 哈希校验
    @Column(name = "file_hash", nullable = false, length = 64)
    private String fileHash;

    @Column(name = "hash_algorithm", nullable = false, length = 20)
    private String hashAlgorithm = "SHA256";

    // 审计信息
    @Embedded
    private AuditInfo auditInfo;

    /**
     * 获取文件扩展名
     */
    public String getFileExtension() {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 检查是否是图片文件
     */
    public boolean isImage() {
        return contentType != null && contentType.startsWith("image/");
    }

    /**
     * 检查是否是PDF文件
     */
    public boolean isPdf() {
        return contentType != null && contentType.equals("application/pdf");
    }

    /**
     * 检查是否是文档文件
     */
    public boolean isDocument() {
        if (contentType == null) {
            return false;
        }
        return contentType.startsWith("application/msword") ||
               contentType.startsWith("application/vnd.openxmlformats-officedocument") ||
               contentType.equals("application/pdf");
    }

    /**
     * 获取文件大小（人类可读格式）
     */
    public String getHumanReadableSize() {
        if (fileSize == null) {
            return "0 B";
        }

        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        } else if (fileSize < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", fileSize / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 检查是否需要预览生成
     */
    public boolean needsPreviewGeneration() {
        return !previewGenerated && (isPdf() || isDocument() || isImage());
    }

    /**
     * 检查是否可预览
     */
    public boolean isPreviewable() {
        return previewGenerated && previewKey != null;
    }

    /**
     * 检查是否可下载
     */
    public boolean canDownload(User user) {
        // 1. 检查附件安全级别
        if (security != null && !security.allowsAccess(user.getSecurityLevel())) {
            return false;
        }

        // 2. 检查材料权限
        return material.canView(user);
    }

    /**
     * 标记为新版本
     */
    public void markAsNewVersion(String note) {
        this.version++;
        this.versionNote = note;
        this.isLatestVersion = true;
        // 更新审计信息
        if (auditInfo != null) {
            auditInfo.preUpdate();
        }
    }

    /**
     * 标记为旧版本
     */
    public void markAsOldVersion() {
        this.isLatestVersion = false;
    }

    /**
     * 获取元数据值
     */
    public String getMetadataValue(String key) {
        // 简化的JSON解析，实际应该使用JSON库
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }

        // 这里只是示例，实际应该使用Jackson或Gson解析JSON
        if (key.equals("page_count") && metadata.contains("\"page_count\":")) {
            // 提取值
            int start = metadata.indexOf("\"page_count\":") + 13;
            int end = metadata.indexOf(",", start);
            if (end == -1) end = metadata.indexOf("}", start);
            if (end > start) {
                return metadata.substring(start, end).trim();
            }
        }
        return null;
    }
}