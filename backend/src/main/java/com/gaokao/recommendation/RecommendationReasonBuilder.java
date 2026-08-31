package com.gaokao.recommendation;

import com.gaokao.entity.University;
import com.gaokao.recommendation.model.EnrollmentTrend;
import com.gaokao.recommendation.model.RankTrend;
import com.gaokao.recommendation.model.RecommendationMetrics;
import com.gaokao.recommendation.model.RecommendationReasonVO;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RiskLevel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 推荐理由生成器（基于真实计算指标拼接可读文案，不虚构录取概率）。
 */
@Component
public class RecommendationReasonBuilder {

    public List<RecommendationReasonVO> build(RecommendationMetrics m,
                                              University university,
                                              RecommendationRequestDTO request) {
        List<RecommendationReasonVO> reasons = new ArrayList<>();

        // 1. 位次对比（始终生成，核心理由）
        reasons.add(buildRankGapReason(m, request));

        // 2. 位次趋势
        if (m.getDataYearCount() >= 2) {
            reasons.add(buildRankTrendReason(m.getRankTrend(), m.getRankChangePercent()));
        }

        // 3. 招生趋势
        if (m.getDataYearCount() >= 2) {
            reasons.add(buildEnrollmentReason(m.getEnrollmentTrend(), m.getEnrollmentChangePercent()));
        }

        // 4. 数据不足降级说明
        if (m.getDataYearCount() < 3) {
            reasons.add(new RecommendationReasonVO(
                    "DATA_INSUFFICIENT",
                    "DATA_INSUFFICIENT",
                    String.format("该校仅有 %d 年录取数据，评估置信度较低，仅供参考。", m.getDataYearCount())));
        }

        // 5. 偏好命中
        if (matchesRegion(request, university)) {
            reasons.add(new RecommendationReasonVO("PREFERENCE", "PREFERENCE_REGION",
                    "该校所在地符合你的地区偏好。"));
        }
        if (matchesType(request, university)) {
            reasons.add(new RecommendationReasonVO("PREFERENCE", "PREFERENCE_TYPE",
                    "该校层次符合你的院校层次偏好。"));
        }

        // 6. 结论
        reasons.add(new RecommendationReasonVO(
                "RISK_LEVEL",
                "RISK_" + m.getRiskLevel().name(),
                "综合评估：该院校属于「" + m.getRiskLevel().getLabel() + "」类。"));

        return reasons;
    }

    private RecommendationReasonVO buildRankGapReason(RecommendationMetrics m, RecommendationRequestDTO request) {
        boolean ahead = m.getRankGap() >= 0;
        String dir = ahead ? "领先" : "落后";
        String text = String.format(
                "该校近三年加权最低录取位次约为 %d 名，当前考生位次为 %d 名，%s约 %d 名（相对%s %.1f%%）。",
                m.getHistoricalAverageRank(), request.getRank(), dir, Math.abs(m.getRankGap()),
                ahead ? "领先" : "落后", Math.abs(m.getRankGapRate()) * 100);
        return new RecommendationReasonVO("RANK_GAP", ahead ? "RANK_GAP_AHEAD" : "RANK_GAP_BEHIND", text);
    }

    private RecommendationReasonVO buildRankTrendReason(RankTrend trend, double changePercent) {
        String text;
        String code = "RANK_TREND_" + trend.name();
        switch (trend) {
            case IMPROVING:
                text = String.format("该校近三年录取位次整体呈上升趋势（较首年 %+.1f%%），报考难度有所下降。", changePercent * 100);
                break;
            case WORSENING:
                text = String.format("该校近三年录取位次整体呈下降趋势（较首年 %+.1f%%），报考难度逐年提高。", changePercent * 100);
                break;
            case VOLATILE:
                text = "该校近三年录取位次波动较大，录取结果存在不确定性。";
                break;
            default:
                text = "该校近三年录取位次整体趋于稳定。";
        }
        return new RecommendationReasonVO("RANK_TREND", code, text);
    }

    private RecommendationReasonVO buildEnrollmentReason(EnrollmentTrend trend, double changePercent) {
        String text;
        String code = "ENROLLMENT_" + trend.name();
        switch (trend) {
            case INCREASING:
                text = String.format("该校最新招生计划较前几年平均增加 %.1f%%，录取机会上升。", Math.abs(changePercent) * 100);
                break;
            case DECREASING:
                text = String.format("该校最新招生计划较前几年平均减少 %.1f%%，已对推荐评分进行风险修正。", Math.abs(changePercent) * 100);
                break;
            default:
                text = "该校招生计划整体保持稳定。";
        }
        return new RecommendationReasonVO("ENROLLMENT_TREND", code, text);
    }

    private boolean matchesRegion(RecommendationRequestDTO request, University university) {
        List<String> prefs = request.getPreferredRegions();
        if (prefs == null || prefs.isEmpty()) {
            return false;
        }
        return prefs.stream().filter(p -> p != null && !p.isBlank())
                .anyMatch(p -> (university.getProvince() != null && university.getProvince().contains(p))
                        || (university.getCity() != null && university.getCity().contains(p))
                        || (p.contains(university.getProvince() == null ? "" : university.getProvince())));
    }

    private boolean matchesType(RecommendationRequestDTO request, University university) {
        List<String> prefs = request.getPreferredUniversityTypes();
        if (prefs == null || prefs.isEmpty()) {
            return false;
        }
        return prefs.stream().filter(p -> p != null && !p.isBlank())
                .anyMatch(p -> p.equals(university.getLevel()));
    }
}
