package com.gaokao.controller;

import com.gaokao.common.Result;
import com.gaokao.dto.VolunteerItemDTO;
import com.gaokao.dto.VolunteerItemUpdateDTO;
import com.gaokao.dto.VolunteerPlanDTO;
import com.gaokao.service.VolunteerItemService;
import com.gaokao.service.VolunteerPlanService;
import com.gaokao.vo.VolunteerItemVO;
import com.gaokao.vo.VolunteerPlanVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "志愿方案", description = "志愿方案与志愿项管理")
@RestController
@RequestMapping("/api/volunteer-plans")
@RequiredArgsConstructor
public class VolunteerPlanController {

    private final VolunteerPlanService planService;
    private final VolunteerItemService itemService;

    @Operation(summary = "创建志愿方案")
    @PostMapping
    public Result<VolunteerPlanVO> create(@Valid @RequestBody VolunteerPlanDTO dto) {
        return Result.success(planService.create(dto));
    }

    @Operation(summary = "我的志愿方案列表")
    @GetMapping
    public Result<List<VolunteerPlanVO>> list() {
        return Result.success(planService.list());
    }

    @Operation(summary = "方案详情")
    @GetMapping("/{id}")
    public Result<VolunteerPlanVO> detail(@PathVariable Long id) {
        return Result.success(planService.detail(id));
    }

    @Operation(summary = "更新方案")
    @PutMapping("/{id}")
    public Result<VolunteerPlanVO> update(@PathVariable Long id, @Valid @RequestBody VolunteerPlanDTO dto) {
        return Result.success(planService.update(id, dto));
    }

    @Operation(summary = "删除方案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        planService.delete(id);
        return Result.success();
    }

    @Operation(summary = "添加志愿项")
    @PostMapping("/{planId}/items")
    public Result<VolunteerItemVO> addItem(@PathVariable Long planId, @Valid @RequestBody VolunteerItemDTO dto) {
        return Result.success(itemService.add(planId, dto));
    }

    @Operation(summary = "更新志愿项")
    @PutMapping("/{planId}/items/{itemId}")
    public Result<VolunteerItemVO> updateItem(@PathVariable Long planId, @PathVariable Long itemId,
                                              @Valid @RequestBody VolunteerItemUpdateDTO dto) {
        return Result.success(itemService.update(planId, itemId, dto));
    }

    @Operation(summary = "删除志愿项")
    @DeleteMapping("/{planId}/items/{itemId}")
    public Result<Void> removeItem(@PathVariable Long planId, @PathVariable Long itemId) {
        itemService.remove(planId, itemId);
        return Result.success();
    }
}
