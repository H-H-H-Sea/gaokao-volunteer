package com.gaokao.recommendation;

import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RecommendationResultVO;

import java.util.List;

public interface RecommendationService {

    /**
     * 生成冲稳保推荐，结果按 recommendationScore 降序。
     */
    List<RecommendationResultVO> recommend(RecommendationRequestDTO request);
}
