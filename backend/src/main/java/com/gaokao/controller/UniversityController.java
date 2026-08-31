package com.gaokao.controller;

import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.query.UniversityQuery;
import com.gaokao.service.UniversityService;
import com.gaokao.vo.UniversityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "院校管理", description = "院校查询相关接口")
@RestController
@RequestMapping("/api/universities")
@RequiredArgsConstructor
public class UniversityController {

    private final UniversityService universityService;

    @Operation(summary = "分页查询院校")
    @GetMapping
    public Result<PageResult<UniversityVO>> list(@Valid UniversityQuery query) {
        return Result.success(universityService.page(query));
    }

    @Operation(summary = "院校详情")
    @GetMapping("/{id}")
    public Result<UniversityVO> detail(
            @Parameter(description = "院校 ID") @PathVariable Long id) {
        return Result.success(universityService.detail(id));
    }
}
