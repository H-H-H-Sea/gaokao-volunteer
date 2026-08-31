package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.dto.VolunteerItemDTO;
import com.gaokao.dto.VolunteerItemUpdateDTO;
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
import com.gaokao.service.VolunteerItemService;
import com.gaokao.vo.VolunteerItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VolunteerItemServiceImpl implements VolunteerItemService {

    private final VolunteerPlanMapper planMapper;
    private final VolunteerItemMapper itemMapper;
    private final UniversityMapper universityMapper;
    private final MajorMapper majorMapper;

    @Override
    public VolunteerItemVO add(Long planId, VolunteerItemDTO dto) {
        checkPlanOwnership(planId);

        University university = universityMapper.selectById(dto.getUniversityId());
        if (university == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "院校不存在");
        }
        if (dto.getMajorId() != null && majorMapper.selectById(dto.getMajorId()) == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "专业不存在");
        }

        VolunteerItem item = new VolunteerItem();
        item.setPlanId(planId);
        item.setUniversityId(dto.getUniversityId());
        item.setMajorId(dto.getMajorId());
        item.setRiskLevel(dto.getRiskLevel());
        item.setSortOrder(nextSortOrder(planId));
        item.setRecommendationScore(dto.getRecommendationScore());
        item.setReason(dto.getReason());
        item.setRemark(dto.getRemark());
        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        itemMapper.insert(item);
        return toVO(item);
    }

    @Override
    public VolunteerItemVO update(Long planId, Long itemId, VolunteerItemUpdateDTO dto) {
        checkPlanOwnership(planId);
        VolunteerItem item = getOwnedItem(planId, itemId);

        if (dto.getMajorId() != null) {
            item.setMajorId(dto.getMajorId());
        }
        if (dto.getRiskLevel() != null) {
            item.setRiskLevel(dto.getRiskLevel());
        }
        if (dto.getSortOrder() != null) {
            item.setSortOrder(dto.getSortOrder());
        }
        if (dto.getRecommendationScore() != null) {
            item.setRecommendationScore(dto.getRecommendationScore());
        }
        if (dto.getReason() != null) {
            item.setReason(dto.getReason());
        }
        if (dto.getRemark() != null) {
            item.setRemark(dto.getRemark());
        }
        itemMapper.updateById(item);
        return toVO(item);
    }

    @Override
    public void remove(Long planId, Long itemId) {
        checkPlanOwnership(planId);
        getOwnedItem(planId, itemId);
        itemMapper.deleteById(itemId);
    }

    private void checkPlanOwnership(Long planId) {
        VolunteerPlan plan = planMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "方案不存在");
        }
        if (!plan.getUserId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "无权操作该方案");
        }
    }

    private VolunteerItem getOwnedItem(Long planId, Long itemId) {
        VolunteerItem item = itemMapper.selectById(itemId);
        if (item == null || !item.getPlanId().equals(planId)) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "志愿项不存在");
        }
        return item;
    }

    private int nextSortOrder(Long planId) {
        List<VolunteerItem> items = itemMapper.selectList(new LambdaQueryWrapper<VolunteerItem>()
                .eq(VolunteerItem::getPlanId, planId));
        return items.stream().mapToInt(VolunteerItem::getSortOrder).max().orElse(0) + 1;
    }

    private VolunteerItemVO toVO(VolunteerItem item) {
        VolunteerItemVO vo = new VolunteerItemVO();
        BeanUtils.copyProperties(item, vo);
        University university = universityMapper.selectById(item.getUniversityId());
        vo.setUniversityName(university != null ? university.getName() : null);
        if (item.getMajorId() != null) {
            Major major = majorMapper.selectById(item.getMajorId());
            vo.setMajorName(major != null ? major.getName() : null);
        }
        return vo;
    }
}
