package com.gaokao.recommendation.major;

import com.gaokao.recommendation.model.RecommendationReasonVO;
import lombok.Data;

import java.util.List;

/**
 * 专业推荐结果。
 */
@Data
public class MajorRecommendationResultVO {

    private Long universityId;
    private String universityName;
    private Long majorId;
    private String majorName;

    private Integer recommendationScore;
    private String riskLevel;
    private Integer rankGap;
    private Double rankGapRate;
    private Integer historicalAverageRank;
    private String rankTrend;
    private String enrollmentTrend;

    /** 实际参与比较的位次（等效位次换算后） */
    private Integer equivalentRankUsed;
    /** 置信度：HIGH / MEDIUM / LOW */
    private String confidence;

    private List<RecommendationReasonVO> reasons;
    private String dataSource;
}
