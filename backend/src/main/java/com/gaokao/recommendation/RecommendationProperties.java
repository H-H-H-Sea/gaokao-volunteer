package com.gaokao.recommendation;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 推荐算法集中配置。
 *
 * <p>说明：本算法为 Demo 规则模型，不构成真实录取概率，仅基于历史位次的启发式规则。</p>
 *
 * <p>默认值与 application.yml 中 {@code recommendation} 段保持一致，测试中可直接 {@code new} 使用默认值。</p>
 */
@Data
@Component
@ConfigurationProperties(prefix = "recommendation")
public class RecommendationProperties {

    // ---------------- recommendationScore 权重（合计 = 1.0） ----------------
    /** 位次匹配权重 */
    private double rankMatchWeight = 0.60;
    /** 录取位次趋势权重 */
    private double rankTrendWeight = 0.15;
    /** 招生计划趋势权重 */
    private double enrollmentWeight = 0.10;
    /** 地区偏好权重 */
    private double regionWeight = 0.05;
    /** 专业偏好权重 */
    private double majorWeight = 0.05;
    /** 院校层次偏好权重 */
    private double typeWeight = 0.05;

    // ---------------- 冲稳保阈值（基于相对位次差 rankGapRate） ----------------
    /** 保：rankGapRate >= safeThreshold */
    private double safeThreshold = 0.15;
    /** 稳：stableLow <= rankGapRate < safeThreshold */
    private double stableLow = 0.0;
    /** 冲：rushLow <= rankGapRate < stableLow；低于 rushLow 不推荐 */
    private double rushLow = -0.10;

    // ---------------- 趋势判定阈值 ----------------
    /** 位次相对变化 <= 该值视为稳定 */
    private double rankStableThreshold = 0.05;
    /** 连续两年反向且绝对值均超过该值视为波动 */
    private double rankVolatileThreshold = 0.08;
    /** 招生相对变化绝对值 <= 该值视为稳定 */
    private double enrollmentStableThreshold = 0.05;

    // ---------------- 历史位次权重（越新权重越高） ----------------
    private double latestYearWeight = 0.5;
    private double previousYearWeight = 0.3;
    private double previousPreviousYearWeight = 0.2;

    // ---------------- 位次匹配分（rankMatch）分段线性参数 ----------------
    /** 理想相对位次差（峰值位置，略领先、处于稳的中部） */
    private double idealRankGapRate = 0.10;
    /** 峰值分数 */
    private double rankMatchPeakScore = 100;
    /** rankGapRate = 0 时的分数（恰好匹配） */
    private double rankMatchMatchScore = 85;
    /** rankGapRate = rushLow 时的分数（冲的最远端） */
    private double rankMatchRushLowScore = 45;
    /** 过度保底衰减的起始位次差 */
    private double rankMatchSafeTurnRate = 0.30;
    /** 过度保底衰减起始分数 */
    private double rankMatchSafeTurnScore = 75;
    /** 过度保底衰减斜率（越缓越不聚类） */
    private double rankMatchTailSlope = 45;
}
