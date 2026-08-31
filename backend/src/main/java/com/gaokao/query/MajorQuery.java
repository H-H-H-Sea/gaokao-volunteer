package com.gaokao.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 专业分页查询参数。
 */
@Data
public class MajorQuery {

    @Min(value = 1, message = "页码最小为 1")
    private long page = 1;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数最大为 100")
    private long size = 10;

    /** 专业名称关键字搜索 */
    private String keyword;

    /** 学科门类筛选 */
    private String category;
}
