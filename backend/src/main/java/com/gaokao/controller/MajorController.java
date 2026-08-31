package com.gaokao.controller;

import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.query.MajorQuery;
import com.gaokao.service.MajorService;
import com.gaokao.vo.MajorVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "专业管理", description = "专业查询相关接口")
@RestController
@RequestMapping("/api/majors")
@RequiredArgsConstructor
public class MajorController {

    private final MajorService majorService;

    @Operation(summary = "分页查询专业")
    @GetMapping
    public Result<PageResult<MajorVO>> list(@Valid MajorQuery query) {
        return Result.success(majorService.page(query));
    }

    @Operation(summary = "专业详情")
    @GetMapping("/{id}")
    public Result<MajorVO> detail(
            @Parameter(description = "专业 ID") @PathVariable Long id) {
        return Result.success(majorService.detail(id));
    }
}
