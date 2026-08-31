package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.dto.VolunteerPlanDTO;
import com.gaokao.entity.Major;
import com.gaokao.entity.University;
import com.gaokao.entity.VolunteerItem;
import com.gaokao.entity.VolunteerPlan;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.mapper.VolunteerItemMapper;
import com.gaokao.mapper.VolunteerPlanMapper;
import com.gaokao.security.SecurityUtils;
import com.gaokao.service.VolunteerPlanService;
import com.gaokao.vo.VolunteerItemVO;
import com.gaokao.vo.VolunteerPlanVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VolunteerPlanServiceImpl implements VolunteerPlanService {

    private final VolunteerPlanMapper planMapper;
    private final VolunteerItemMapper itemMapper;
    private final UniversityMapper universityMapper;
    private final MajorMapper majorMapper;

    @Override
    public VolunteerPlanVO create(VolunteerPlanDTO dto) {
        VolunteerPlan plan = new VolunteerPlan();
        plan.setUserId(SecurityUtils.getCurrentUserId());
        BeanUtils.copyProperties(dto, plan);
        LocalDateTime now = LocalDateTime.now();
        plan.setCreatedAt(now);
        plan.setUpdatedAt(now);
        planMapper.insert(plan);
        return toVO(plan, List.of());
    }

    @Override
    public List<VolunteerPlanVO> list() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<VolunteerPlan> plans = planMapper.selectList(new LambdaQueryWrapper<VolunteerPlan>()
                .eq(VolunteerPlan::getUserId, userId)
                .orderByDesc(VolunteerPlan::getCreatedAt));
        return buildVOs(plans);
    }

    @Override
    public VolunteerPlanVO detail(Long id) {
        return buildVO(getOwnedPlan(id));
    }

    @Override
    public VolunteerPlanVO update(Long id, VolunteerPlanDTO dto) {
        VolunteerPlan plan = getOwnedPlan(id);
        plan.setName(dto.getName());
        plan.setProvince(dto.getProvince());
        plan.setYear(dto.getYear());
        plan.setSubjectType(dto.getSubjectType());
        plan.setCandidateScore(dto.getCandidateScore());
        plan.setCandidateRank(dto.getCandidateRank());
        planMapper.updateById(plan);
        return buildVO(plan);
    }

    @Override
    public void delete(Long id) {
        VolunteerPlan plan = getOwnedPlan(id);
        itemMapper.delete(new LambdaQueryWrapper<VolunteerItem>()
                .eq(VolunteerItem::getPlanId, plan.getId()));
        planMapper.deleteById(plan.getId());
    }

    private VolunteerPlan getOwnedPlan(Long id) {
        VolunteerPlan plan = planMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "方案不存在");
        }
        if (!plan.getUserId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "无权操作该方案");
        }
        return plan;
    }

    private List<VolunteerPlanVO> buildVOs(List<VolunteerPlan> plans) {
        if (plans.isEmpty()) {
            return List.of();
        }
        List<Long> planIds = plans.stream().map(VolunteerPlan::getId).toList();
        List<VolunteerItem> items = itemMapper.selectList(new LambdaQueryWrapper<VolunteerItem>()
                .in(VolunteerItem::getPlanId, planIds)
                .orderByAsc(VolunteerItem::getSortOrder));
        Map<Long, List<VolunteerItem>> itemsByPlan = items.stream()
                .collect(Collectors.groupingBy(VolunteerItem::getPlanId));

        Map<Long, String> uniNames = fetchUniversityNames(items);
        Map<Long, String> majorNames = fetchMajorNames(items);

        return plans.stream().map(plan -> {
            VolunteerPlanVO vo = new VolunteerPlanVO();
            BeanUtils.copyProperties(plan, vo);
            List<VolunteerItem> planItems = itemsByPlan.getOrDefault(plan.getId(), List.of());
            vo.setItems(planItems.stream()
                    .map(item -> toItemVO(item, uniNames, majorNames))
                    .toList());
            return vo;
        }).toList();
    }

    private VolunteerPlanVO buildVO(VolunteerPlan plan) {
        List<VolunteerItem> items = itemMapper.selectList(new LambdaQueryWrapper<VolunteerItem>()
                .eq(VolunteerItem::getPlanId, plan.getId())
                .orderByAsc(VolunteerItem::getSortOrder));
        Map<Long, String> uniNames = fetchUniversityNames(items);
        Map<Long, String> majorNames = fetchMajorNames(items);
        return toVO(plan, items.stream().map(item -> toItemVO(item, uniNames, majorNames)).toList());
    }

    private VolunteerPlanVO toVO(VolunteerPlan plan, List<VolunteerItemVO> items) {
        VolunteerPlanVO vo = new VolunteerPlanVO();
        BeanUtils.copyProperties(plan, vo);
        vo.setItems(items);
        return vo;
    }

    private Map<Long, String> fetchUniversityNames(List<VolunteerItem> items) {
        Set<Long> ids = items.stream().map(VolunteerItem::getUniversityId).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return universityMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(University::getId, University::getName));
    }

    private Map<Long, String> fetchMajorNames(List<VolunteerItem> items) {
        Set<Long> ids = items.stream().map(VolunteerItem::getMajorId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return majorMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Major::getId, Major::getName));
    }

    private VolunteerItemVO toItemVO(VolunteerItem item, Map<Long, String> uniNames, Map<Long, String> majorNames) {
        VolunteerItemVO vo = new VolunteerItemVO();
        BeanUtils.copyProperties(item, vo);
        vo.setUniversityName(uniNames.get(item.getUniversityId()));
        vo.setMajorName(item.getMajorId() == null ? null : majorNames.get(item.getMajorId()));
        return vo;
    }
}
