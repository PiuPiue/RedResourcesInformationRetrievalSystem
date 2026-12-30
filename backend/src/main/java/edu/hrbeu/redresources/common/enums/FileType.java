package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

@Getter
@AllArgsConstructor
public enum FileType {
    PDF("PDF", "PDF文档"),
    WORD("WORD", "Word/Office文档"),
    VIDEO("VIDEO", "视频"),
    AUDIO("AUDIO", "音频"),
    IMAGE("IMAGE", "图片"),
    OTHER("OTHER", "其他");

    private final String code;
    private final String label;

    public static Optional<FileType> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values()).filter(v -> v.code.equalsIgnoreCase(code.trim())).findFirst();
    }

    public static FileType detectByFilename(String filename) {
        if (filename == null || !filename.contains(".")) {
            return OTHER;
        }
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return switch (ext) {
            case "pdf" -> PDF;
            case "doc", "docx", "ppt", "pptx", "xls", "xlsx" -> WORD;
            case "mp4", "mov", "avi", "mkv", "webm", "flv" -> VIDEO;
            case "mp3", "wav", "aac", "flac", "ogg", "m4a" -> AUDIO;
            case "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg" -> IMAGE;
            default -> OTHER;
        };
    }
}
