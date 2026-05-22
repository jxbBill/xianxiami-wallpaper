package com.xxmserver.domain.enums;

/**
 * 壁纸用户交互类型枚举
 */
public enum WallpaperActionType {

    SCORE("score"),
    DOWNLOAD("download");

    private final String value;

    WallpaperActionType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * 根据字符串值获取对应的枚举
     */
    public static WallpaperActionType fromValue(String value) {
        for (WallpaperActionType type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid action type: " + value);
    }
}

