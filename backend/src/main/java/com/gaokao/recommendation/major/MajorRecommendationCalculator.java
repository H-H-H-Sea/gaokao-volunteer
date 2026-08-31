package com.gaokao.recommendation.major;

import com.gaokao.entity.Major;
import com.gaokao.entity.MajorAdmissionRecord;
import com.gaokao.entity.University;
import com.gaokao.recommendation.model.EnrollmentTrend;
import com.gaokao.recommendation.model.RankTrend;
import com.gaokao.recommendation.model.RecommendationReasonVO;
import com.gaokao.recommendation.model.RiskLevel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 专业级推荐核心计算器（规则可解释，不输出录取概率）。
 */
@Component
public class MajorRecommendationCalculator {

    private final MajorRecommendationProperties props;

    public MajorRecommendationCalculator(MajorRecommendationProperties props) {
        this.props = props;
    }

    /**
     * 计算单个专业（院校+专业）的推荐结果；0 年历史数据返回 null。
     *
     * @param effectiveRank 等效位次（已按目标年份换算）
     * @param degraded      等效位次是否发生降级（使用原始位次）
     */
    public MajorRecommendationResultVO calculate(University university, Major major,
                                                 List<MajorAdmissionRecord> records,
                                                 int effectiveRank, boolean degraded,
                                                 MajorRecommendationRequestDTO request) {
        if (records == null || records.isEmpty()) {
            return null; // 0 年数据：不推荐
        }

        List<Integer> ranks = records.stream().map(MajorAdmissionRecord::getMinRank).toList();
        List<Integer> counts = records.stream().map(MajorAdmissionRecord::getEnrollmentCount).toList();

        // 加权平均位次（最新年权重最高）
        double[] baseWeights = {
                props.getPreviousPreviousYearWeight(),
                props.getPreviousYearWeight(),
                props.getLatestYearWeight()
        };
        int historicalAverageRank = (int) Math.round(weightedAvg(ranks, baseWeights));

        int rankGap = historicalAverageRank - effectiveRank;
        double rankGapRate = historicalAverageRank == 0 ? 0 : rankGap / (double) historicalAverageRank;

        RankTrend rankTrend = computeRankTrend(ranks);
        EnrollmentTrend enrollmentTrend = computeEnrollmentTrend(counts);

        // 冲稳保判定（相对位次差）
        RiskLevel riskLevel;
        if (rankGapRate >= props.getSafeThreshold()) {
            riskLevel = RiskLevel.SAFE;
        } else if (rankGapRate >= props.getStableLow()) {
            riskLevel = RiskLevel.STABLE;
        } else if (rankGapRate >= props.getRushLow()) {
            riskLevel = RiskLevel.RUSH;
        } else {
            return null; // 差距过大，不推荐
        }

        int score = computeScore(rankGapRate, rankTrend, enrollmentTrend, university, major, request);

        // 置信度：数据年数 + 等效位次是否降级
        String confidence;
        if (degraded) {
            confidence = "LOW";
        } else if (records.size() >= 3) {
            confidence = "HIGH";
        } else if (records.size() == 2) {
            confidence = "MEDIUM";
        } else {
            confidence = "LOW";
        }

        MajorRecommendationResultVO vo = new MajorRecommendationResultVO();
        vo.setUniversityId(university.getId());
        vo.setUniversityName(university.getName());
        vo.setMajorId(major.getId());
        vo.setMajorName(major.getName());
        vo.setRecommendationScore(score);
        vo.setRiskLevel(riskLevel.name());
        vo.setRankGap(rankGap);
        vo.setRankGapRate(round4(rankGapRate));
        vo.setHistoricalAverageRank(historicalAverageRank);
        vo.setRankTrend(rankTrend.name());
        vo.setEnrollmentTrend(enrollmentTrend.name());
        vo.setEquivalentRankUsed(effectiveRank);
        vo.setConfidence(confidence);
        vo.setReasons(buildReasons(vo, university, major, records, degraded, request));
        vo.setDataSource(records.get(0).getDataSource());
        return vo;
    }

    // ------------------------------------------------------------------
    // 理由
    // ------------------------------------------------------------------
    private List<RecommendationReasonVO> buildReasons(MajorRecommendationResultVO vo, University university,
                                                      Major major, List<MajorAdmissionRecord> records,
                                                      boolean degraded, MajorRecommendationRequestDTO request) {
        List<RecommendationReasonVO> reasons = new ArrayList<>();

        boolean ahead = vo.getRankGap() >= 0;
        String dir = ahead ? "领先" : "落后";
        reasons.add(new RecommendationReasonVO("RANK_GAP", ahead ? "RANK_GAP_AHEAD" : "RANK_GAP_BEHIND",
                String.format("该专业近三年加权最低录取位次约 %d 名，当前等效位次约 %d 名，%s约 %d 名。",
                        vo.getHistoricalAverageRank(), vo.getEquivalentRankUsed(), dir, Math.abs(vo.getRankGap()))));

        if (records.size() >= 2) {
            reasons.add(buildRankTrendReason(vo.getRankTrend()));
            reasons.add(buildEnrollmentReason(vo.getEnrollmentTrend()));
        }

        if (records.size() < 3) {
            reasons.add(new RecommendationReasonVO("DATA_INSUFFICIENT", "DATA_INSUFFICIENT",
                    String.format("该专业仅有 %d 年录取数据，评估置信度较低，仅供参考。", records.size())));
        }

        if (degraded) {
            reasons.add(new RecommendationReasonVO("DATA_INSUFFICIENT", "RANK_DEGRADED",
                    "部分年份一分一段数据缺失，本次使用原始位次近似比较。"));
        }

        if (matchesMajorPreference(request.getPreferredMajors(), major)) {
            reasons.add(new RecommendationReasonVO("PREFERENCE", "PREFERENCE_MAJOR",
                    "该专业符合你的专业偏好。"));
        }
        if (matchesRegion(request.getPreferredRegions(), university)) {
            reasons.add(new RecommendationReasonVO("PREFERENCE", "PREFERENCE_REGION",
                    "该校所在地符合你的地区偏好。"));
        }

        reasons.add(new RecommendationReasonVO("RISK_LEVEL", "RISK_" + vo.getRiskLevel(),
                "综合评估：该专业属于「" + RiskLevel.valueOf(vo.getRiskLevel()).getLabel() + "」类。"));

        return reasons;
    }

    private RecommendationReasonVO buildRankTrendReason(String trend) {
        if ("IMPROVING".equals(trend)) return new RecommendationReasonVO("RANK_TREND", "RANK_TREND_IMPROVING", "该专业近三年录取位次整体呈上升趋势，报考难度有所下降。");
        if ("WORSENING".equals(trend)) return new RecommendationReasonVO("RANK_TREND", "RANK_TREND_WORSENING", "该专业近三年录取位次整体呈下降趋势，报考难度逐年提高。");
        if ("VOLATILE".equals(trend)) return new RecommendationReasonVO("RANK_TREND", "RANK_TREND_VOLATILE", "该专业近三年录取位次波动较大，录取结果存在不确定性。");
        return new RecommendationReasonVO("RANK_TREND", "RANK_TREND_STABLE", "该专业近三年录取位次总体趋于稳定。");
    }

    private RecommendationReasonVO buildEnrollmentReason(String trend) {
        if ("INCREASING".equals(trend)) return new RecommendationReasonVO("ENROLLMENT_TREND", "ENROLLMENT_INCREASING", "该专业招生人数整体增加，录取机会上升。");
        if ("DECREASING".equals(trend)) return new RecommendationReasonVO("ENROLLMENT_TREND", "ENROLLMENT_DECREASING", "该专业招生人数整体减少，已对推荐评分进行风险修正。");
        return new RecommendationReasonVO("ENROLLMENT_TREND", "ENROLLMENT_STABLE", "该专业招生人数整体保持稳定。");
    }

    // ------------------------------------------------------------------
    // 评分
    // ------------------------------------------------------------------
    private int computeScore(double rankGapRate, RankTrend rankTrend, EnrollmentTrend enrollmentTrend,
                             University university, Major major, MajorRecommendationRequestDTO request) {
        double rankMatch = rankMatchScore(rankGapRate);

        double rankTrendScore = 70;
        if (rankTrend == RankTrend.IMPROVING) rankTrendScore = 100;
        else if (rankTrend == RankTrend.WORSENING) rankTrendScore = 40;
        else if (rankTrend == RankTrend.VOLATILE) rankTrendScore = 50;

        double enrollmentScore = 70;
        if (enrollmentTrend == EnrollmentTrend.INCREASING) enrollmentScore = 100;
        else if (enrollmentTrend == EnrollmentTrend.DECREASING) enrollmentScore = 40;

        double majorPref = preferenceScore(request.getPreferredMajors(), major.getName() + " " + major.getCategory());
        double regionScore = preferenceScore(request.getPreferredRegions(),
                nonNull(university.getProvince()) + " " + nonNull(university.getCity()));
        double typeScore = preferenceScore(request.getPreferredUniversityTypes(), nonNull(university.getLevel()));

        double score = rankMatch * props.getRankMatchWeight()
                + rankTrendScore * props.getRankTrendWeight()
                + enrollmentScore * props.getEnrollmentWeight()
                + majorPref * props.getMajorPreferenceWeight()
                + regionScore * props.getRegionWeight()
                + typeScore * props.getTypeWeight();

        return (int) clamp(Math.round(score), 0, 100);
    }

    /** 位次匹配分：分段线性，峰值在略领先处，过度保底平缓衰减 */
    private double rankMatchScore(double rankGapRate) {
        double ideal = props.getIdealRankGapRate();
        double matchScore = props.getRankMatchMatchScore();
        double peak = props.getRankMatchPeakScore();
        double rushLow = props.getRushLow();
        double rushLowScore = props.getRankMatchRushLowScore();
        double safeTurnRate = props.getRankMatchSafeTurnRate();
        double safeTurnScore = props.getRankMatchSafeTurnScore();
        double tailSlope = props.getRankMatchTailSlope();

        double score;
        if (rankGapRate <= 0) {
            double slope = (matchScore - rushLowScore) / (0 - rushLow);
            score = matchScore + rankGapRate * slope;
        } else if (rankGapRate <= ideal) {
            double slope = (peak - matchScore) / ideal;
            score = matchScore + rankGapRate * slope;
        } else if (rankGapRate <= safeTurnRate) {
            double slope = (safeTurnScore - peak) / (safeTurnRate - ideal);
            score = peak + (rankGapRate - ideal) * slope;
        } else {
            score = safeTurnScore - (rankGapRate - safeTurnRate) * tailSlope;
        }
        return clamp(score, 0, 100);
    }

    private double preferenceScore(List<String> prefs, String haystack) {
        if (prefs == null || prefs.isEmpty()) {
            return 70;
        }
        boolean match = prefs.stream()
                .filter(p -> p != null && !p.isBlank())
                .anyMatch(p -> haystack.contains(p) || p.contains(haystack.trim()));
        return match ? 100 : 40;
    }

    private boolean matchesMajorPreference(List<String> prefs, Major major) {
        if (prefs == null || prefs.isEmpty()) {
            return false;
        }
        String haystack = major.getName() + " " + major.getCategory();
        return prefs.stream().filter(p -> p != null && !p.isBlank())
                .anyMatch(haystack::contains);
    }

    private boolean matchesRegion(List<String> prefs, University university) {
        if (prefs == null || prefs.isEmpty()) {
            return false;
        }
        return prefs.stream().filter(p -> p != null && !p.isBlank())
                .anyMatch(p -> nonNull(university.getProvince()).contains(p)
                        || nonNull(university.getCity()).contains(p));
    }

    // ------------------------------------------------------------------
    // 趋势
    // ------------------------------------------------------------------
    private RankTrend computeRankTrend(List<Integer> ranks) {
        int n = ranks.size();
        if (n >= 3) {
            int r1 = ranks.get(0), r2 = ranks.get(1), r3 = ranks.get(2);
            double c1 = (r2 - r1) / (double) r1;
            double c2 = (r3 - r2) / (double) r2;
            if (c1 * c2 < 0 && Math.abs(c1) > props.getRankVolatileThreshold() && Math.abs(c2) > props.getRankVolatileThreshold()) {
                return RankTrend.VOLATILE;
            }
            double overall = (r3 - r1) / (double) r1;
            if (Math.abs(overall) <= props.getRankStableThreshold()) return RankTrend.STABLE;
            return overall > 0 ? RankTrend.IMPROVING : RankTrend.WORSENING;
        } else if (n == 2) {
            double overall = (ranks.get(1) - ranks.get(0)) / (double) ranks.get(0);
            if (Math.abs(overall) <= props.getRankStableThreshold()) return RankTrend.STABLE;
            return overall > 0 ? RankTrend.IMPROVING : RankTrend.WORSENING;
        }
        return RankTrend.STABLE;
    }

    private EnrollmentTrend computeEnrollmentTrend(List<Integer> counts) {
        int n = counts.size();
        if (n >= 2) {
            int latest = counts.get(n - 1);
            double prevMean = counts.subList(0, n - 1).stream().mapToDouble(Integer::doubleValue).average().orElse(latest);
            if (prevMean == 0) return EnrollmentTrend.STABLE;
            double change = (latest - prevMean) / prevMean;
            if (change > props.getEnrollmentStableThreshold()) return EnrollmentTrend.INCREASING;
            if (change < -props.getEnrollmentStableThreshold()) return EnrollmentTrend.DECREASING;
        }
        return EnrollmentTrend.STABLE;
    }

    // ------------------------------------------------------------------
    // 工具
    // ------------------------------------------------------------------
    private double weightedAvg(List<Integer> values, double[] baseWeights) {
        int n = values.size();
        double sumW = 0, sum = 0;
        for (int i = 0; i < n; i++) {
            double w = baseWeights[baseWeights.length - n + i];
            sumW += w;
            sum += values.get(i) * w;
        }
        return sumW == 0 ? 0 : sum / sumW;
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
