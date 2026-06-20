package com.sky.meet.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页响应
 *
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {

    private List<T> records;

    private long total;

    private long page;

    private long size;

    /** 总页数 */
    private long pages;

    /** 是否有下一页 */
    private boolean hasNext;

    /**
     * 从 MyBatis-Plus Page 对象构建 PageVO
     */
    public static <T> PageVO<T> from(Page<?> mpPage, List<T> records) {
        return new PageVO<>(
                records,
                mpPage.getTotal(),
                mpPage.getCurrent(),
                mpPage.getSize(),
                mpPage.getPages(),
                mpPage.hasNext()
        );
    }

    /**
     * 从 MyBatis-Plus Page 对象构建 PageVO，并按转换器映射元素
     */
    public static <E, T> PageVO<T> from(Page<E> mpPage, Function<E, T> converter) {
        List<T> records = mpPage.getRecords().stream()
                .map(converter)
                .collect(Collectors.toList());
        return from(mpPage, records);
    }
}
