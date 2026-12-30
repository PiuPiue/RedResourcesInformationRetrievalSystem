package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SearchMode {
    KEYWORD("KEYWORD", "关键词检索"),
    VECTOR("VECTOR", "向量语义检索"),
    HYBRID("HYBRID", "混合检索");

    private final String code;
    private final String label;
}
