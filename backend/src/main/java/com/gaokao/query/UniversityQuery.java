package com.gaokao.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 院校分页查询参数。
 */
@Data
public class UniversityQuery {

    @Min(value = 1, message = "页码最小为 1")
    private long page = 1;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数最大为 100")
    private long size = 10;

    /** 院校名称关键字搜索 */
    private String keyword;

    /** 地区筛选 */
    private String province;

    /** 层次筛选：985 / 211 / 双一流 / 普通本科 */
    private String level;

    /** 类型筛选：综合 / 理工 / 财经 等 */
    private String type;
}
