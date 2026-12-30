package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
@AllArgsConstructor
public enum ResourceType {
    PAPER("PAPER", "论文", "LW"),
    NEWSPAPER("NEWSPAPER", "报刊", "BK"),
    BOOK("BOOK", "书籍", "SJ"),
    VIDEO("VIDEO", "视频", "SP"),
    RELIC("RELIC", "文物", "WW"),
    FILM("FILM", "影视作品", "YS"),
    STORY("STORY", "红色故事", "GS"),
    ARCHIVE("ARCHIVE", "档案史料", "DA"),
    VENUE("VENUE", "文化场馆", "CG"),
    MEDIA_REPORT("MEDIA_REPORT", "媒体报道", "MT");

    private final String code;
    private final String label;
    private final String codePrefix;

    public static Optional<ResourceType> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values()).filter(v -> v.code.equalsIgnoreCase(code.trim())).findFirst();
    }
}
