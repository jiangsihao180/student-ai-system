package com.campus.study.exception;

/**
 * 资源未找到异常（如按 ID、学号、工号、课程号查询不到对应记录）。
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(404, message);
    }

    public static ResourceNotFoundException of(String resourceName, Object identifier) {
        return new ResourceNotFoundException(resourceName + "不存在：" + identifier);
    }
}
