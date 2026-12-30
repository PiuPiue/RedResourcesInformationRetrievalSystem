package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PreviewStatus {
    NOT_NEEDED("NOT_NEEDED", "无需转码"),
    CONVERTING("CONVERTING", "转码中"),
    READY("READY", "可预览"),
    FAILED("FAILED", "转码失败");

    private final String code;
    private final String label;
}
