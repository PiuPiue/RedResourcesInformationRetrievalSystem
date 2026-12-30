package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VectorStatus {
    NONE("NONE", "未向量化"),
    PENDING("PENDING", "解析中"),
    COMPLETED("COMPLETED", "已完成"),
    FAILED("FAILED", "解析失败");

    private final String code;
    private final String label;
}
