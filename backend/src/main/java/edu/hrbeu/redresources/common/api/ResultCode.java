package edu.hrbeu.redresources.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "参数校验失败或请求非法"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源或文件不存在"),
    CONFLICT(409, "数据冲突"),
    INTERNAL_ERROR(500, "服务端内部错误");

    private final int code;
    private final String message;
}
