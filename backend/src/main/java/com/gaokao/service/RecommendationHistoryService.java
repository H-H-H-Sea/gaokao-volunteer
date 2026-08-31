package com.gaokao.service;

import com.gaokao.dto.RecommendationHistoryRequestDTO;
import com.gaokao.entity.RecommendationHistory;

import java.util.List;

public interface RecommendationHistoryService {

    RecommendationHistory save(RecommendationHistoryRequestDTO dto);

    List<RecommendationHistory> list();

    RecommendationHistory detail(Long id);

    void delete(Long id);
}
