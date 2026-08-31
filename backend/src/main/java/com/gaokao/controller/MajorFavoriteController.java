package com.gaokao.controller;

import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.service.MajorFavoriteService;
import com.gaokao.vo.MajorFavoriteVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "专业收藏", description = "专业收藏 / 取消收藏")
@Validated
@RestController
@RequestMapping("/api/favorites/majors")
@RequiredArgsConstructor
public class MajorFavoriteController {

    private final MajorFavoriteService majorFavoriteService;

    @Operation(summary = "收藏专业")
    @PostMapping("/{universityId}/{majorId}")
    public Result<Void> add(@PathVariable Long universityId, @PathVariable Long majorId) {
        majorFavoriteService.add(universityId, majorId);
        return Result.success();
    }

    @Operation(summary = "取消收藏专业")
    @DeleteMapping("/{universityId}/{majorId}")
    public Result<Void> remove(@PathVariable Long universityId, @PathVariable Long majorId) {
        majorFavoriteService.remove(universityId, majorId);
        return Result.success();
    }

    @Operation(summary = "我的专业收藏")
    @GetMapping
    public Result<PageResult<MajorFavoriteVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) long page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size) {
        return Result.success(majorFavoriteService.page(page, size));
    }
}
