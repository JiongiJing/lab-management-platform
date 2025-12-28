package com.labmanagement.domain.enums;

/**
 * 基础材料状态枚举
 */
public enum MaterialStatus {
    DRAFT("草稿"),
    ACTIVE("活跃"),
    ARCHIVED("已归档"),
    DELETED("已删除");

    private final String displayName;

    MaterialStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * 检查是否为活跃状态
     */
    public boolean isActive() {
        return this == ACTIVE;
    }

    /**
     * 检查是否为可编辑状态
     */
    public boolean isEditable() {
        return this == DRAFT || this == ACTIVE;
    }

    /**
     * 检查是否为终止状态
     */
    public boolean isTerminal() {
        return this == ARCHIVED || this == DELETED;
    }
}