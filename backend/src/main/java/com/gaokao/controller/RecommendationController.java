package com.gaokao.controller;

import com.gaokao.common.Result;
import com.gaokao.recommendation.RecommendationService;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RecommendationResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "智能推荐", description = "志愿推荐相关接口")
@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @Operation(summary = "生成冲稳保志愿推荐")
    @PostMapping
    public Result<List<RecommendationResultVO>> recommend(
            @Valid @RequestBody RecommendationRequestDTO request) {
        return Result.success(recommendationService.recommend(request));
    }
}
