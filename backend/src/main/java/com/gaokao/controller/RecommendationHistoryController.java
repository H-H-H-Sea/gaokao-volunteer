package com.gaokao.controller;

import com.gaokao.common.Result;
import com.gaokao.dto.RecommendationHistoryRequestDTO;
import com.gaokao.entity.RecommendationHistory;
import com.gaokao.service.RecommendationHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "推荐历史", description = "推荐历史持久化")
@RestController
@RequestMapping("/api/recommendation-history")
@RequiredArgsConstructor
public class RecommendationHistoryController {

    private final RecommendationHistoryService recommendationHistoryService;

    @Operation(summary = "保存推荐历史")
    @PostMapping
    public Result<RecommendationHistory> save(@Valid @RequestBody RecommendationHistoryRequestDTO dto) {
        return Result.success(recommendationHistoryService.save(dto));
    }

    @Operation(summary = "我的推荐历史")
    @GetMapping
    public Result<List<RecommendationHistory>> list() {
        return Result.success(recommendationHistoryService.list());
    }

    @Operation(summary = "推荐历史详情")
    @GetMapping("/{id}")
    public Result<RecommendationHistory> detail(@PathVariable Long id) {
        return Result.success(recommendationHistoryService.detail(id));
    }

    @Operation(summary = "删除推荐历史")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recommendationHistoryService.delete(id);
        return Result.success();
    }
}
