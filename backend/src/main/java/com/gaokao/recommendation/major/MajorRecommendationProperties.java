package com.gaokao.recommendation.major;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 专业级推荐集中配置（权重与阈值，不散落 magic number）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "gaokao.major-recommendation")
public class MajorRecommendationProperties {

    // ---------------- recommendationScore 权重（合计 = 1.0） ----------------
    /** 专业位次匹配权重 */
    private double rankMatchWeight = 0.55;
    /** 专业位次趋势权重 */
    private double rankTrendWeight = 0.15;
    /** 招生人数趋势权重 */
    private double enrollmentWeight = 0.10;
    /** 专业偏好权重 */
    private double majorPreferenceWeight = 0.10;
    /** 地区偏好权重 */
    private double regionWeight = 0.05;
    /** 院校层次偏好权重 */
    private double typeWeight = 0.05;

    // ---------------- 冲稳保阈值（相对位次差 rankGapRate） ----------------
    private double safeThreshold = 0.15;
    private double stableLow = 0.0;
    private double rushLow = -0.10;

    // ---------------- 趋势判定阈值 ----------------
    private double rankStableThreshold = 0.05;
    private double rankVolatileThreshold = 0.08;
    private double enrollmentStableThreshold = 0.05;

    // ---------------- 历史位次权重（越新权重越高） ----------------
    private double latestYearWeight = 0.5;
    private double previousYearWeight = 0.3;
    private double previousPreviousYearWeight = 0.2;

    // ---------------- 位次匹配分段线性参数 ----------------
    private double idealRankGapRate = 0.10;
    private double rankMatchPeakScore = 100;
    private double rankMatchMatchScore = 85;
    private double rankMatchRushLowScore = 45;
    private double rankMatchSafeTurnRate = 0.30;
    private double rankMatchSafeTurnScore = 75;
    private double rankMatchTailSlope = 45;
}
