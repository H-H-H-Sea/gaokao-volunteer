package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.dto.RecommendationHistoryRequestDTO;
import com.gaokao.entity.RecommendationHistory;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.RecommendationHistoryMapper;
import com.gaokao.security.SecurityUtils;
import com.gaokao.service.RecommendationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationHistoryServiceImpl implements RecommendationHistoryService {

    private final RecommendationHistoryMapper recommendationHistoryMapper;

    @Override
    public RecommendationHistory save(RecommendationHistoryRequestDTO dto) {
        RecommendationHistory history = new RecommendationHistory();
        BeanUtils.copyProperties(dto, history);
        history.setUserId(SecurityUtils.getCurrentUserId());
        recommendationHistoryMapper.insert(history);
        return history;
    }

    @Override
    public List<RecommendationHistory> list() {
        Long userId = SecurityUtils.getCurrentUserId();
        return recommendationHistoryMapper.selectList(new LambdaQueryWrapper<RecommendationHistory>()
                .eq(RecommendationHistory::getUserId, userId)
                .orderByDesc(RecommendationHistory::getId));
    }

    @Override
    public RecommendationHistory detail(Long id) {
        return getOwned(id);
    }

    @Override
    public void delete(Long id) {
        RecommendationHistory history = getOwned(id);
        recommendationHistoryMapper.deleteById(history.getId());
    }

    private RecommendationHistory getOwned(Long id) {
        RecommendationHistory history = recommendationHistoryMapper.selectById(id);
        if (history == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "推荐历史不存在");
        }
        if (!history.getUserId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "无权操作该记录");
        }
        return history;
    }
}
