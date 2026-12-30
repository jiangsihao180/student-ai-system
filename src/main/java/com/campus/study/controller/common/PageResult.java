package com.campus.study.controller.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * 分页结果封装。
 * <p>
 * Service 层返回的是 Spring Data 的 {@code Page}，直接返回给前端会带上大量
 * 与页面无关的结构（如 Sort、Pageable 内部字段），因此在这里转换成页面需要的
 * 少量字段：当前页数据、页码、每页条数、总条数、总页数与是否存在下一页。
 *
 * @param <T> 每行数据的类型（可以是实体，也可以是 Repository 的投影视图）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** 当前页数据 */
    private List<T> content;

    /** 当前页码，从 0 开始 */
    private int page;

    /** 每页条数 */
    private int size;

    /** 符合条件的总记录数 */
    private long totalElements;

    /** 总页数 */
    private int totalPages;

    /** 是否还有下一页，前端据此决定“下一页”按钮是否可用 */
    private boolean hasNext;

    /**
     * 由 Spring Data 的 Page 转换而来（不改变元素类型）。
     */
    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext());
    }

    /**
     * 由 Spring Data 的 Page 转换而来，并把元素逐个映射为页面需要的视图对象。
     */
    public static <S, T> PageResult<T> of(Page<S> page, Function<S, T> mapper) {
        return new PageResult<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext());
    }
}
