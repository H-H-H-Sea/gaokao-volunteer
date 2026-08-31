package com.gaokao.recommendation.major;

import java.util.List;

public interface MajorRecommendationService {

    List<MajorRecommendationResultVO> recommend(MajorRecommendationRequestDTO request);
}
