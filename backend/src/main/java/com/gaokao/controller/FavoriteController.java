package com.gaokao.controller;

import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.service.FavoriteService;
import com.gaokao.vo.UniversityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

@Tag(name = "院校收藏", description = "收藏 / 取消收藏院校")
@Validated
@RestController
@RequestMapping("/api/favorites/universities")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "收藏院校")
    @PostMapping("/{universityId}")
    public Result<Void> add(@Parameter(description = "院校 ID") @PathVariable Long universityId) {
        favoriteService.add(universityId);
        return Result.success();
    }

    @Operation(summary = "取消收藏院校")
    @DeleteMapping("/{universityId}")
    public Result<Void> remove(@PathVariable Long universityId) {
        favoriteService.remove(universityId);
        return Result.success();
    }

    @Operation(summary = "分页查询我的收藏")
    @GetMapping
    public Result<PageResult<UniversityVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) long page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size) {
        return Result.success(favoriteService.page(page, size));
    }
}
