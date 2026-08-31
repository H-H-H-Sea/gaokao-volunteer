package com.gaokao.recommendation.model;

import lombok.Data;

import java.util.List;

/**
 * 推荐结果。
 */
@Data
public class RecommendationResultVO {

    private Long universityId;
    private String universityName;

    /** 综合推荐分 0-100 */
    private int recommendationScore;

    /** 冲稳保：RUSH / STABLE / SAFE */
    private String riskLevel;

    /** 绝对位次差（正 = 考生领先） */
    private int rankGap;

    /** 相对位次差 rankGap / historicalAverageRank */
    private double rankGapRate;

    /** 近三年加权平均最低录取位次 */
    private int historicalAverageRank;

    /** 位次趋势：IMPROVING / STABLE / WORSENING / VOLATILE */
    private String rankTrend;

    /** 招生趋势：INCREASING / STABLE / DECREASING */
    private String enrollmentTrend;

    /** 可解释推荐理由 */
    private List<RecommendationReasonVO> reasons;

    /** 数据来源：MOCK / REAL */
    private String dataSource;
}
