package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.entity.MajorAdmissionRecord;
import com.gaokao.mapper.MajorAdmissionRecordMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "专业级录取", description = "专业级历史录取记录查询")
@RestController
@RequestMapping("/api/major-admission-records")
@RequiredArgsConstructor
public class MajorAdmissionRecordController {

    private final MajorAdmissionRecordMapper majorAdmissionRecordMapper;

    @Operation(summary = "查询专业级历史录取记录")
    @GetMapping
    public Result<List<MajorAdmissionRecord>> list(
            @RequestParam Long universityId,
            @RequestParam(required = false) Long majorId) {
        LambdaQueryWrapper<MajorAdmissionRecord> wrapper = new LambdaQueryWrapper<MajorAdmissionRecord>()
                .eq(MajorAdmissionRecord::getUniversityId, universityId)
                .eq(majorId != null, MajorAdmissionRecord::getMajorId, majorId)
                .orderByDesc(MajorAdmissionRecord::getYear);
        return Result.success(majorAdmissionRecordMapper.selectList(wrapper));
    }
}
