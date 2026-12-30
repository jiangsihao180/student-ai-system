package com.campus.study.controller.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Controller 层统一响应体。
 * <p>
 * 所有接口返回同一个结构，前端只需判断 {@code code} 即可区分成功与失败：
 * <pre>
 * { "code": 200, "message": "ok", "data": {...} }
 * { "code": 400, "message": "学号不能为空", "data": null }
 * </pre>
 *
 * @param <T> 业务数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /** 业务状态码，与 HTTP 状态码保持一致（200 成功、400 参数/业务错误、404 资源不存在、500 服务器异常） */
    private int code;

    /** 提示信息，成功为 "ok"，失败为可直接展示给用户的错误说明 */
    private String message;

    /** 业务数据，失败时为 null */
    private T data;

    /**
     * 成功响应（带数据）。
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "ok", data);
    }

    /**
     * 成功响应（无数据，用于删除等操作）。
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(200, "ok", null);
    }

    /**
     * 失败响应。
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
