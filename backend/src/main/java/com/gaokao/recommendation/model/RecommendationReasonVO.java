package com.gaokao.recommendation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 推荐理由（可解释）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationReasonVO {

    /** 理由类型：RANK_GAP / RANK_TREND / ENROLLMENT_TREND / PREFERENCE / DATA_INSUFFICIENT / RISK_LEVEL */
    private String type;

    /** 稳定标识，如 RANK_GAP_AHEAD */
    private String code;

    /** 中文文案 */
    private String text;
}
