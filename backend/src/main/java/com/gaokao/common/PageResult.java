package com.gaokao.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应体。
 */
@Data
public class PageResult<T> implements Serializable {

    private long total;
    private List<T> records;
    private long page;
    private long size;

    public static <T> PageResult<T> of(IPage<?> page, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setRecords(records);
        result.setPage(page.getCurrent());
        result.setSize(page.getSize());
        return result;
    }
}
