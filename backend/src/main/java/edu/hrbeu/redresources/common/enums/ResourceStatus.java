package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResourceStatus {
    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    OFFLINE(2, "已下架");

    private final int code;
    private final String label;

    public static boolean isValid(Integer code) {
        if (code == null) {
            return false;
        }
        return code == 0 || code == 1 || code == 2;
    }
}
