package com.labmanagement.domain.enums;

/**
 * 附件类型枚举
 */
public enum AttachmentType {
    MAIN_DOCUMENT("主文档"),
    SUPPLEMENTARY("补充材料"),
    REVIEW_COMMENT("评审意见"),
    REVISION("修改稿"),
    PROOF("校样"),
    SCAN("扫描件"),
    PHOTO("照片"),
    OTHER("其他");

    private final String displayName;

    AttachmentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * 检查是否为文档类型
     */
    public boolean isDocument() {
        return this == MAIN_DOCUMENT || this == SUPPLEMENTARY || this == REVISION || this == PROOF;
    }

    /**
     * 检查是否为评审相关
     */
    public boolean isReviewRelated() {
        return this == REVIEW_COMMENT;
    }

    /**
     * 检查是否为图像类型
     */
    public boolean isImage() {
        return this == SCAN || this == PHOTO;
    }

    /**
     * 检查是否为主要文件
     */
    public boolean isPrimary() {
        return this == MAIN_DOCUMENT;
    }
}