package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.dto.DataImportRequest;
import com.gaokao.entity.DataImportBatch;
import com.gaokao.entity.DataImportError;
import com.gaokao.importer.DataImportService;
import com.gaokao.mapper.DataImportBatchMapper;
import com.gaokao.mapper.DataImportErrorMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据导入接口（开发环境使用，非匿名公开生产接口）。
 */
@Tag(name = "数据导入", description = "CSV 导入与批次追踪")
@RestController
@RequestMapping("/api/data-imports")
@RequiredArgsConstructor
public class DataImportController {

    private final DataImportService dataImportService;
    private final DataImportBatchMapper batchMapper;
    private final DataImportErrorMapper errorMapper;

    @Operation(summary = "导入批次列表")
    @GetMapping
    public Result<List<DataImportBatch>> list() {
        return Result.success(batchMapper.selectList(
                new LambdaQueryWrapper<DataImportBatch>().orderByDesc(DataImportBatch::getId)));
    }

    @Operation(summary = "导入批次详情（含错误记录）")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        DataImportBatch batch = batchMapper.selectById(id);
        List<DataImportError> errors = errorMapper.selectList(
                new LambdaQueryWrapper<DataImportError>().eq(DataImportError::getBatchId, id));
        Map<String, Object> result = new HashMap<>();
        result.put("batch", batch);
        result.put("errors", errors);
        return Result.success(result);
    }

    @Operation(summary = "导入一分一段表（开发环境）")
    @PostMapping("/score-segments")
    public Result<DataImportBatch> importScoreSegments(@Valid @RequestBody DataImportRequest request) {
        return Result.success(dataImportService.importScoreSegments(request));
    }

    @Operation(summary = "导入专业级历史录取记录（开发环境）")
    @PostMapping("/major-admission-records")
    public Result<DataImportBatch> importMajorAdmissionRecords(@Valid @RequestBody DataImportRequest request) {
        return Result.success(dataImportService.importMajorAdmissionRecords(request));
    }
}
