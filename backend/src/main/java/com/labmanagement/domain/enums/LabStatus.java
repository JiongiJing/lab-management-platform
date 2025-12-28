package com.labmanagement.domain.enums;

/**
 * 实验室状态枚举
 */
public enum LabStatus {
    ACTIVE("活跃"),
    INACTIVE("未激活"),
    ARCHIVED("已归档");

    private final String displayName;

    LabStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}