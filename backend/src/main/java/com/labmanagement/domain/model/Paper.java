package com.labmanagement.domain.model;

import com.labmanagement.domain.enums.MaterialType;
import com.labmanagement.domain.enums.PaperStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 文章材料实体
 */
@Entity
@Table(name = "materials")
@DiscriminatorValue("PAPER")
@Getter
@Setter
public class Paper extends Material {

    // 文章特有属性存储在JSONB字段中
    // 我们使用@Column(columnDefinition = "JSONB")来存储结构化数据

    // 文章状态（覆盖基类的状态逻辑）
    @Transient
    private PaperStatus paperStatus;

    // 期刊/会议信息
    @Column(name = "journal")
    private String journal;

    @Column(name = "doi", length = 100)
    private String doi;

    // 日期信息
    @Column(name = "submission_date")
    private LocalDate submissionDate;

    @Column(name = "acceptance_date")
    private LocalDate acceptanceDate;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    // 作者信息（存储在JSONB中）
    @Column(name = "authors", columnDefinition = "JSONB")
    private String authorsJson;

    @Column(name = "abstract_text", columnDefinition = "TEXT")
    private String abstractText;

    @Column(name = "keywords")
    private String keywords;

    // 引用信息
    @Column(name = "citation_count")
    private Integer citationCount = 0;

    @Column(name = "citation_url", length = 500)
    private String citationUrl;

    // 投稿信息
    @Column(name = "submission_id")
    private String submissionId;

    @Column(name = "review_comments", columnDefinition = "JSONB")
    private String reviewComments;

    // 关联最新版本文件
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_version_id")
    private Attachment latestVersion;

    /**
     * 获取材料类型
     */
    @Override
    public MaterialType getType() {
        return MaterialType.PAPER;
    }

    /**
     * 获取文章状态
     * 从JSONB字段中解析或使用默认逻辑
     */
    public PaperStatus getPaperStatus() {
        if (paperStatus != null) {
            return paperStatus;
        }

        // 根据基类状态推导文章状态
        switch (getStatus()) {
            case DRAFT:
                return PaperStatus.DRAFT;
            case ACTIVE:
                // 这里需要更复杂的逻辑，根据其他字段判断
                if (submissionDate != null && acceptanceDate == null) {
                    return PaperStatus.UNDER_REVIEW;
                } else if (acceptanceDate != null && publicationDate == null) {
                    return PaperStatus.ACCEPTED;
                } else if (publicationDate != null) {
                    return PaperStatus.PUBLISHED;
                }
                return PaperStatus.DRAFT;
            case ARCHIVED:
                return PaperStatus.ARCHIVED;
            default:
                return PaperStatus.DRAFT;
        }
    }

    /**
     * 设置文章状态
     */
    public void setPaperStatus(PaperStatus paperStatus) {
        this.paperStatus = paperStatus;

        // 同步更新基类状态
        switch (paperStatus) {
            case DRAFT:
            case UNDER_REVIEW_INTERNAL:
            case INTERNAL_REVISION:
            case READY_FOR_SUBMISSION:
                setStatus(com.labmanagement.domain.enums.MaterialStatus.DRAFT);
                break;
            case SUBMITTED:
            case UNDER_REVIEW:
            case MINOR_REVISION:
            case MAJOR_REVISION:
            case REVISION_SUBMITTED:
            case ACCEPTED:
            case PROOFREADING:
            case PROOF_APPROVED:
            case PUBLISHED:
                setStatus(com.labmanagement.domain.enums.MaterialStatus.ACTIVE);
                break;
            case WITHDRAWN:
            case ARCHIVED:
                setStatus(com.labmanagement.domain.enums.MaterialStatus.ARCHIVED);
                break;
        }
    }

    /**
     * 检查文章是否已发表
     */
    public boolean isPublished() {
        return publicationDate != null;
    }

    /**
     * 检查文章是否正在评审中
     */
    public boolean isUnderReview() {
        PaperStatus status = getPaperStatus();
        return status == PaperStatus.UNDER_REVIEW_INTERNAL ||
               status == PaperStatus.UNDER_REVIEW;
    }

    /**
     * 检查文章是否需要修改
     */
    public boolean needsRevision() {
        PaperStatus status = getPaperStatus();
        return status == PaperStatus.MINOR_REVISION ||
               status == PaperStatus.MAJOR_REVISION ||
               status == PaperStatus.INTERNAL_REVISION;
    }

    /**
     * 获取文章的所有版本
     */
    public List<Attachment> getPaperVersions() {
        return getAttachments().stream()
            .filter(a -> a.getAttachmentType().name().equals("MAIN_DOCUMENT"))
            .toList();
    }

    /**
     * 获取最新版本的文章文件
     */
    public Attachment getLatestPaperVersion() {
        return getPaperVersions().stream()
            .filter(Attachment::isLatestVersion)
            .findFirst()
            .orElse(null);
    }

    /**
     * 获取评审意见附件
     */
    public List<Attachment> getReviewAttachments() {
        return getAttachments().stream()
            .filter(a -> a.getAttachmentType().name().equals("REVIEW_COMMENT"))
            .toList();
    }
}