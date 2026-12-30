package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LinkType {
    LOCAL("LOCAL", "站内文件"),
    EXTERNAL("EXTERNAL", "外部链接");

    private final String code;
    private final String label;
}
