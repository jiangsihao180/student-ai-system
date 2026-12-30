package com.campus.study.controller.advice;

import com.campus.study.controller.common.ApiResponse;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理器，把 Service 层与框架抛出的异常统一转换成 {@link ApiResponse}。
 * <p>
 * 统一后的好处：页面无论请求成功还是失败，拿到的都是同一套 {code, message, data} 结构，
 * 前端不需要为每种错误单独处理；HTTP 状态码与业务 code 保持一致，方便用 curl / 浏览器直接验证。
 * <ul>
 *   <li>业务异常（BusinessException / ResourceNotFoundException）→ 400 或 404，message 直接展示给用户</li>
 *   <li>参数缺失、类型不匹配、请求体格式错误 → 400</li>
 *   <li>请求方式不支持 → 405</li>
 *   <li>数据库唯一键/约束冲突 → 409</li>
 *   <li>未预期异常 → 500，日志记录完整堆栈，响应只给简要提示</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常：Service 层抛出的可预期错误（参数校验失败、唯一性冲突、删除保护、资源不存在等）。
     * ResourceNotFoundException 是其子类，code 为 404，因此这里统一处理。
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        log.warn("业务异常：code={}, message={}", ex.getCode(), ex.getMessage());
        return build(resolveStatus(ex.getCode()), ex.getMessage());
    }

    /**
     * 请求参数缺失（例如缺少必填的 studentId、semester）。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(MissingServletRequestParameterException ex) {
        String message = "缺少必要参数：" + ex.getParameterName();
        log.warn(message);
        return build(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * 路径变量或查询参数类型不匹配（例如把 abc 传给 Long 类型的 id）。
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "参数格式错误：" + ex.getName() + " 的取值不合法";
        log.warn("{}（value={}）", message, ex.getValue());
        return build(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * 请求体不是合法 JSON，或字段类型无法转换。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException ex) {
        log.warn("请求体解析失败：{}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.BAD_REQUEST, "请求体格式错误，请检查 JSON 内容与字段类型");
    }

    /**
     * 请求方法不支持（例如对只支持 GET 的接口发 POST）。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.warn("请求方法不支持：{}", ex.getMessage());
        return build(HttpStatus.METHOD_NOT_ALLOWED, "不支持的请求方法：" + ex.getMethod());
    }

    /**
     * 数据库约束冲突（例如并发下两个请求同时新增同一学号，最终由唯一索引拦下）。
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.error("数据库约束冲突", ex);
        return build(HttpStatus.CONFLICT, "数据冲突：唯一字段重复或违反数据库约束");
    }

    /**
     * 兜底处理：未被上面规则命中的异常，记录完整堆栈，对外只返回简要提示。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
        log.error("未预期异常", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误，请稍后再试");
    }

    /**
     * 构造统一格式的错误响应，HTTP 状态码与业务 code 保持一致。
     */
    private ResponseEntity<ApiResponse<Void>> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ApiResponse.error(status.value(), message));
    }

    /**
     * 把业务异常里的 code 转成 HTTP 状态码；非法 code（非标准状态码）统一按 400 处理，避免响应构造失败。
     */
    private HttpStatus resolveStatus(int code) {
        HttpStatus status = HttpStatus.resolve(code);
        return status == null ? HttpStatus.BAD_REQUEST : status;
    }
}
