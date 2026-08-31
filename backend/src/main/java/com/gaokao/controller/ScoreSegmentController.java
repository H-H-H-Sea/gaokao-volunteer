package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.entity.ScoreSegment;
import com.gaokao.mapper.ScoreSegmentMapper;
import com.gaokao.query.EquivalentRankQuery;
import com.gaokao.service.EquivalentRankService;
import com.gaokao.vo.EquivalentRankResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "一分一段", description = "一分一段查询与跨年份等效位次换算")
@RestController
@RequestMapping("/api/score-segments")
@RequiredArgsConstructor
public class ScoreSegmentController {

    private final ScoreSegmentMapper scoreSegmentMapper;
    private final EquivalentRankService equivalentRankService;

    @Operation(summary = "查询一分一段表")
    @GetMapping
    public Result<List<ScoreSegment>> list(
            @RequestParam String province,
            @RequestParam Integer year,
            @RequestParam(required = false) String subjectType) {
        LambdaQueryWrapper<ScoreSegment> wrapper = new LambdaQueryWrapper<ScoreSegment>()
                .eq(ScoreSegment::getProvince, province)
                .eq(ScoreSegment::getYear, year)
                .eq(subjectType != null && !subjectType.isBlank(), ScoreSegment::getSubjectType, subjectType)
                .orderByDesc(ScoreSegment::getScore);
        return Result.success(scoreSegmentMapper.selectList(wrapper));
    }

    @Operation(summary = "跨年份等效位次换算")
    @GetMapping("/equivalent-rank")
    public Result<EquivalentRankResult> equivalentRank(@Valid EquivalentRankQuery query) {
        return Result.success(equivalentRankService.convert(query));
    }
}
