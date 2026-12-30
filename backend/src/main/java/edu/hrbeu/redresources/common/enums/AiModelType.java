package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AiModelType {
    EMBEDDING("EMBEDDING", "向量模型"),
    CHAT("CHAT", "对话/理解模型");

    private final String code;
    private final String label;
}
