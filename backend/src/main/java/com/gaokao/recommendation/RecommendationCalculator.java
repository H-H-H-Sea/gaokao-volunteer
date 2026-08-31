package com.gaokao.recommendation;

import com.gaokao.entity.AdmissionRecord;
import com.gaokao.entity.EnrollmentPlan;
import com.gaokao.entity.University;
import com.gaokao.recommendation.model.EnrollmentTrend;
import com.gaokao.recommendation.model.RankTrend;
import com.gaokao.recommendation.model.RecommendationMetrics;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RiskLevel;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 推荐算法核心计算器（纯规则，可解释）。
 *
 * <p>说明：本算法为 Demo 规则模型，不构成真实录取概率。</p>
 */
@Component
public class RecommendationCalculator {

    private final RecommendationProperties props;

    public RecommendationCalculator(RecommendationProperties props) {
        this.props = props;
    }

    /**
     * 计算单个院校的推荐指标。
     *
     * @param records 该院校近三年录取记录（按年份升序）
     * @param plans   该院校近三年招生计划（按年份升序）
     * @return 指标；无历史数据或位次差距过大（不推荐）时返回 null
     */
    public RecommendationMetrics calculate(University university,
                                           List<AdmissionRecord> records,
                                           List<EnrollmentPlan> plans,
                                           RecommendationRequestDTO request) {
        if (records == null || records.isEmpty()) {
            return null;
        }

        List<Integer> ranks = records.stream().map(AdmissionRecord::getMinRank).toList();
        List<Integer> planCounts = plans.stream().map(EnrollmentPlan::getPlanCount).toList();

        // 近三年加权平均位次（最新年权重最高）
        double[] baseWeights = {
                props.getPreviousPreviousYearWeight(),
                props.getPreviousYearWeight(),
                props.getLatestYearWeight()
        };
        int historicalAverageRank = (int) Math.round(weightedAvg(ranks, baseWeights));

        // 位次差（高考位次越小越优秀）
        int rankGap = historicalAverageRank - request.getRank();
        double rankGapRate = historicalAverageRank == 0 ? 0 : rankGap / (double) historicalAverageRank;

        // 趋势
        RankTrend rankTrend = computeRankTrend(ranks);
        EnrollmentTrend enrollmentTrend = computeEnrollmentTrend(planCounts);

        // 冲稳保判定（主要基于相对位次差 rankGapRate）
        RiskLevel riskLevel;
        if (rankGapRate >= props.getSafeThreshold()) {
            riskLevel = RiskLevel.SAFE;
        } else if (rankGapRate >= props.getStableLow()) {
            riskLevel = RiskLevel.STABLE;
        } else if (rankGapRate >= props.getRushLow()) {
            riskLevel = RiskLevel.RUSH;
        } else {
            return null; // 位次差距过大，不推荐
        }

        int score = computeScore(rankGapRate, rankTrend, enrollmentTrend, university, request);

        RecommendationMetrics metrics = new RecommendationMetrics();
        metrics.setHistoricalAverageRank(historicalAverageRank);
        metrics.setRankGap(rankGap);
        metrics.setRankGapRate(round4(rankGapRate));
        metrics.setRankTrend(rankTrend);
        metrics.setEnrollmentTrend(enrollmentTrend);
        metrics.setRiskLevel(riskLevel);
        metrics.setRecommendationScore(score);
        metrics.setDataYearCount(records.size());
        metrics.setRankChangePercent(computeRankChangePercent(ranks));
        metrics.setEnrollmentChangePercent(computeEnrollmentChangePercent(planCounts));
        return metrics;
    }

    // ------------------------------------------------------------------
    // 内部计算
    // ------------------------------------------------------------------

    private RankTrend computeRankTrend(List<Integer> ranks) {
        int n = ranks.size();
        if (n >= 3) {
            int r1 = ranks.get(0);
            int r2 = ranks.get(1);
            int r3 = ranks.get(2);
            double c1 = (r2 - r1) / (double) r1;
            double c2 = (r3 - r2) / (double) r2;
            boolean volatilePattern = c1 * c2 < 0
                    && Math.abs(c1) > props.getRankVolatileThreshold()
                    && Math.abs(c2) > props.getRankVolatileThreshold();
            if (volatilePattern) {
                return RankTrend.VOLATILE;
            }
            double overall = (r3 - r1) / (double) r1;
            if (Math.abs(overall) <= props.getRankStableThreshold()) {
                return RankTrend.STABLE;
            }
            return overall > 0 ? RankTrend.IMPROVING : RankTrend.WORSENING;
        } else if (n == 2) {
            double overall = (ranks.get(1) - ranks.get(0)) / (double) ranks.get(0);
            if (Math.abs(overall) <= props.getRankStableThreshold()) {
                return RankTrend.STABLE;
            }
            return overall > 0 ? RankTrend.IMPROVING : RankTrend.WORSENING;
        }
        return RankTrend.STABLE; // 仅一年，无趋势
    }

    private EnrollmentTrend computeEnrollmentTrend(List<Integer> counts) {
        int n = counts.size();
        if (n >= 2) {
            int latest = counts.get(n - 1);
            double prevMean = counts.subList(0, n - 1).stream()
                    .mapToDouble(Integer::doubleValue).average().orElse(latest);
            if (prevMean == 0) {
                return EnrollmentTrend.STABLE;
            }
            double change = (latest - prevMean) / prevMean;
            if (change > props.getEnrollmentStableThreshold()) {
                return EnrollmentTrend.INCREASING;
            }
            if (change < -props.getEnrollmentStableThreshold()) {
                return EnrollmentTrend.DECREASING;
            }
        }
        return EnrollmentTrend.STABLE;
    }

    private int computeScore(double rankGapRate, RankTrend rankTrend, EnrollmentTrend enrollmentTrend,
                             University university, RecommendationRequestDTO request) {
        // 位次匹配分：分段线性，峰值在略领先处，过度保底时平缓衰减避免聚类
        double rankMatch = rankMatchScore(rankGapRate);

        // 位次趋势分
        double rankTrendScore = 70;
        if (rankTrend == RankTrend.IMPROVING) rankTrendScore = 100;
        else if (rankTrend == RankTrend.WORSENING) rankTrendScore = 40;
        else if (rankTrend == RankTrend.VOLATILE) rankTrendScore = 50;

        // 招生趋势分
        double enrollmentScore = 70;
        if (enrollmentTrend == EnrollmentTrend.INCREASING) enrollmentScore = 100;
        else if (enrollmentTrend == EnrollmentTrend.DECREASING) enrollmentScore = 40;

        // 偏好匹配分
        double regionScore = preferenceScore(request.getPreferredRegions(),
                List.of(nonNull(university.getProvince()), nonNull(university.getCity())));
        double typeScore = preferenceScore(request.getPreferredUniversityTypes(),
                List.of(nonNull(university.getLevel())));
        double majorScore = majorPreferenceScore(request.getPreferredMajors(), university);

        double score = rankMatch * props.getRankMatchWeight()
                + rankTrendScore * props.getRankTrendWeight()
                + enrollmentScore * props.getEnrollmentWeight()
                + regionScore * props.getRegionWeight()
                + majorScore * props.getMajorWeight()
                + typeScore * props.getTypeWeight();

        return (int) clamp(Math.round(score), 0, 100);
    }

    /**
     * 位次匹配分：连续分段线性函数。
     * <p>峰值在略领先处（idealRankGapRate），落后侧线性下降，过度保底侧用平缓斜率衰减，
     * 避免大量院校封底导致分数聚类。</p>
     */
    private double rankMatchScore(double rankGapRate) {
        double ideal = props.getIdealRankGapRate();
        double matchScore = props.getRankMatchMatchScore();
        double peakScore = props.getRankMatchPeakScore();
        double rushLow = props.getRushLow();
        double rushLowScore = props.getRankMatchRushLowScore();
        double safeTurnRate = props.getRankMatchSafeTurnRate();
        double safeTurnScore = props.getRankMatchSafeTurnScore();
        double tailSlope = props.getRankMatchTailSlope();

        double score;
        if (rankGapRate <= 0) {
            // 落后（冲）：从 matchScore 线性降至 rushLowScore
            double slope = (matchScore - rushLowScore) / (0 - rushLow);
            score = matchScore + rankGapRate * slope;
        } else if (rankGapRate <= ideal) {
            // 0 到 ideal 线性上升至峰值
            double slope = (peakScore - matchScore) / ideal;
            score = matchScore + rankGapRate * slope;
        } else if (rankGapRate <= safeTurnRate) {
            // ideal 到 safeTurnRate 线性下降
            double slope = (safeTurnScore - peakScore) / (safeTurnRate - ideal);
            score = peakScore + (rankGapRate - ideal) * slope;
        } else {
            // 过度保底：平缓衰减，避免聚类
            score = safeTurnScore - (rankGapRate - safeTurnRate) * tailSlope;
        }
        return clamp(score, 0, 100);
    }

    private double preferenceScore(List<String> prefs, List<String> values) {
        if (prefs == null || prefs.isEmpty()) {
            return 70; // 未设置偏好，中性分
        }
        boolean match = prefs.stream()
                .filter(p -> p != null && !p.isBlank())
                .anyMatch(p -> values.stream().anyMatch(v -> v != null && (v.contains(p) || p.contains(v))));
        return match ? 100 : 40;
    }

    private double majorPreferenceScore(List<String> prefs, University university) {
        if (prefs == null || prefs.isEmpty()) {
            return 70;
        }
        // V1 简化：基于院校类型/标签/简介做关键字匹配，后续接入 university_major 后改为精确匹配
        String haystack = String.join(" ",
                nonNull(university.getType()), nonNull(university.getTags()), nonNull(university.getDescription()));
        boolean match = prefs.stream()
                .filter(p -> p != null && !p.isBlank())
                .anyMatch(haystack::contains);
        return match ? 100 : 40;
    }

    // ------------------------------------------------------------------
    // 工具方法
    // ------------------------------------------------------------------

    /** 加权平均（baseWeights 从旧到新，取最后 n 个并重新归一化） */
    private double weightedAvg(List<Integer> values, double[] baseWeights) {
        int n = values.size();
        double sumW = 0;
        double sum = 0;
        for (int i = 0; i < n; i++) {
            double w = baseWeights[baseWeights.length - n + i];
            sumW += w;
            sum += values.get(i) * w;
        }
        return sumW == 0 ? 0 : sum / sumW;
    }

    private double computeRankChangePercent(List<Integer> ranks) {
        int n = ranks.size();
        if (n >= 2) {
            return (ranks.get(n - 1) - ranks.get(0)) / (double) ranks.get(0);
        }
        return 0;
    }

    private double computeEnrollmentChangePercent(List<Integer> counts) {
        int n = counts.size();
        if (n >= 2) {
            int latest = counts.get(n - 1);
            double prevMean = counts.subList(0, n - 1).stream()
                    .mapToDouble(Integer::doubleValue).average().orElse(latest);
            return prevMean == 0 ? 0 : (latest - prevMean) / prevMean;
        }
        return 0;
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private double round4(double v) {
        return Math.round(v * 10000) / 10000.0;
    }

    private String nonNull(String s) {
        return s == null ? "" : s;
    }
}
