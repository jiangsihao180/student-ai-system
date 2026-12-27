package com.campus.study.exception;

import lombok.Getter;

/**
 * 通用业务异常，用于封装参数校验失败、业务规则冲突等可预期的错误。
 * <p>
 * 供 Controller 层全局异常处理器统一捕获并返回给前端。
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 业务状态码（默认 400 表示请求参数或业务规则不合法）。
     */
    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
