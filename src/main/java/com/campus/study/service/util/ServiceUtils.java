package com.campus.study.service.util;

import com.campus.study.exception.BusinessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Service 层通用校验与分页参数构造工具类。
 */
public final class ServiceUtils {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private ServiceUtils() {
    }

    /**
     * 去除字符串首尾空白；若为空串或 null 则统一返回 null。
     */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * 校验字符串非空，否则抛出业务异常。
     */
    public static String requireNonBlank(String value, String fieldLabel) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new BusinessException(fieldLabel + "不能为空");
        }
        return trimmed;
    }

    /**
     * 校验对象非空，否则抛出业务异常。
     */
    public static <T> T requireNonNull(T value, String fieldLabel) {
        if (value == null) {
            throw new BusinessException(fieldLabel + "不能为空");
        }
        return value;
    }

    /**
     * 构造安全边界的分页参数：页码最小为 0，每页条数限制在 [1, 100]。
     */
    public static Pageable buildPageable(int page, int size, Sort sort) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, sort);
    }

    /**
     * 按主键升序构造分页参数。
     */
    public static Pageable buildPageable(int page, int size) {
        return buildPageable(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}
