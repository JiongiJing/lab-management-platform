package com.labmanagement.domain.enums;

/**
 * 材料类型枚举
 */
public enum MaterialType {
    PAPER("文章"),
    PATENT("专利"),
    PROJECT("项目"),
    EQUIPMENT("设备"),
    IDENTITY("身份信息");

    private final String displayName;

    MaterialType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * 检查是否为敏感类型
     */
    public boolean isSensitive() {
        return this == IDENTITY;
    }

    /**
     * 检查是否需要特殊处理
     */
    public boolean requiresSpecialHandling() {
        return this == IDENTITY || this == PATENT;
    }

    /**
     * 获取所有非敏感类型
     */
    public static MaterialType[] getNonSensitiveTypes() {
        return new MaterialType[]{PAPER, PROJECT, EQUIPMENT};
    }
}