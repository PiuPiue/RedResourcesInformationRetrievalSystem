package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActionType {
    LOGIN("LOGIN", "登录"),
    SEARCH("SEARCH", "检索"),
    VIEW("VIEW", "浏览详情"),
    DOWNLOAD("DOWNLOAD", "文件下载"),
    EXTERNAL_JUMP("EXTERNAL_JUMP", "外链跳转"),
    CREATE("CREATE", "新增"),
    UPDATE("UPDATE", "更新"),
    DELETE("DELETE", "删除"),
    IMPORT("IMPORT", "批量导入");

    private final String code;
    private final String label;
}
