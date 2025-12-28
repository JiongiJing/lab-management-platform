package com.labmanagement.domain.enums;

/**
 * 文章状态枚举
 */
public enum PaperStatus {
    // 撰写阶段
    DRAFT("草稿", "文章正在撰写中"),
    UNDER_REVIEW_INTERNAL("内部评审中", "课题组内部评审"),
    INTERNAL_REVISION("内部修改中", "根据内部评审意见修改"),

    // 投稿阶段
    READY_FOR_SUBMISSION("准备投稿", "文章已完成，准备投稿"),
    SUBMITTED("已投稿", "已提交到期刊/会议"),
    UNDER_REVIEW("外审中", "期刊/会议评审中"),

    // 修改阶段
    MINOR_REVISION("小修", "需要小幅度修改"),
    MAJOR_REVISION("大修", "需要大幅度修改"),
    REVISION_SUBMITTED("修改稿已提交", "修改稿已提交"),

    // 录用阶段
    ACCEPTED("已录用", "文章已被接收"),
    PROOFREADING("校对中", "正在校对排版稿"),
    PROOF_APPROVED("校对完成", "校对完成，等待发表"),

    // 发表阶段
    PUBLISHED("已发表", "文章已正式发表"),
    WITHDRAWN("已撤稿", "文章已撤回"),

    // 归档阶段
    ARCHIVED("已归档", "文章已归档");

    private final String displayName;
    private final String description;

    PaperStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 检查是否为撰写阶段
     */
    public boolean isWritingPhase() {
        return this == DRAFT || this == UNDER_REVIEW_INTERNAL || this == INTERNAL_REVISION;
    }

    /**
     * 检查是否为投稿阶段
     */
    public boolean isSubmissionPhase() {
        return this == READY_FOR_SUBMISSION || this == SUBMITTED || this == UNDER_REVIEW;
    }

    /**
     * 检查是否为修改阶段
     */
    public boolean isRevisionPhase() {
        return this == MINOR_REVISION || this == MAJOR_REVISION || this == REVISION_SUBMITTED;
    }

    /**
     * 检查是否为录用阶段
     */
    public boolean isAcceptancePhase() {
        return this == ACCEPTED || this == PROOFREADING || this == PROOF_APPROVED;
    }

    /**
     * 检查是否为发表阶段
     */
    public boolean isPublicationPhase() {
        return this == PUBLISHED;
    }

    /**
     * 检查是否为终止状态
     */
    public boolean isTerminal() {
        return this == WITHDRAWN || this == ARCHIVED;
    }

    /**
     * 检查是否需要附件
     */
    public boolean requiresAttachment() {
        return this == SUBMITTED || this == REVISION_SUBMITTED;
    }
}