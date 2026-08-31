package com.gaokao.recommendation.model;

import lombok.Data;

/**
 * 单个院校的推荐指标中间结果（供 Calculator 输出、ReasonBuilder 使用）。
 */
@Data
public class RecommendationMetrics {

    private int historicalAverageRank;
    private int rankGap;
    private double rankGapRate;
    private RankTrend rankTrend;
    private EnrollmentTrend enrollmentTrend;
    private RiskLevel riskLevel;
    private int recommendationScore;

    /** 有效数据年数（1 / 2 / 3） */
    private int dataYearCount;

    /** 位次相对变化（用于理由文案，正=变容易） */
    private double rankChangePercent;

    /** 招生相对变化（用于理由文案，正=扩招） */
    private double enrollmentChangePercent;
}
