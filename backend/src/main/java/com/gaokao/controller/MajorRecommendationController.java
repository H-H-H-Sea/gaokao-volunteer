package com.gaokao.controller;

import com.gaokao.common.Result;
import com.gaokao.recommendation.major.MajorRecommendationRequestDTO;
import com.gaokao.recommendation.major.MajorRecommendationResultVO;
import com.gaokao.recommendation.major.MajorRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "专业推荐", description = "专业级冲稳保推荐")
@RestController
@RequestMapping("/api/recommendations/majors")
@RequiredArgsConstructor
public class MajorRecommendationController {

    private final MajorRecommendationService majorRecommendationService;

    @Operation(summary = "生成专业级冲稳保推荐")
    @PostMapping
    public Result<List<MajorRecommendationResultVO>> recommend(
            @Valid @RequestBody MajorRecommendationRequestDTO request) {
        return Result.success(majorRecommendationService.recommend(request));
    }
}
