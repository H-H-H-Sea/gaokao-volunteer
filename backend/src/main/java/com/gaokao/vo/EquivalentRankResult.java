package com.gaokao.vo;

import lombok.Data;

/**
 * 跨年份等效位次换算结果。
 */
@Data
public class EquivalentRankResult {

    private Integer sourceYear;
    private Integer targetYear;
    private Integer originalRank;
    private Integer equivalentRank;
    private Double originalPercentile;
    private Double targetPercentile;
    /** 置信度：HIGH / LOW */
    private String confidence;
    /** 数据来源：MOCK / REAL */
    private String dataSource;
    /** 降级说明（数据缺失时非空） */
    private String note;
}
