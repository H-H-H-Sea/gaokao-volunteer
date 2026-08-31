package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.entity.University;
import com.gaokao.entity.UniversityFavorite;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.UniversityFavoriteMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.security.SecurityUtils;
import com.gaokao.service.FavoriteService;
import com.gaokao.vo.UniversityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UniversityFavoriteMapper favoriteMapper;
    private final UniversityMapper universityMapper;

    @Override
    public void add(Long universityId) {
        Long userId = SecurityUtils.getCurrentUserId();
        University university = universityMapper.selectById(universityId);
        if (university == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "院校不存在");
        }
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<UniversityFavorite>()
                .eq(UniversityFavorite::getUserId, userId)
                .eq(UniversityFavorite::getUniversityId, universityId));
        if (count > 0) {
            throw new BusinessException(Result.CODE_BAD_REQUEST, "已收藏该院校");
        }
        UniversityFavorite favorite = new UniversityFavorite();
        favorite.setUserId(userId);
        favorite.setUniversityId(universityId);
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(favorite);
    }

    @Override
    public void remove(Long universityId) {
        Long userId = SecurityUtils.getCurrentUserId();
        favoriteMapper.delete(new LambdaQueryWrapper<UniversityFavorite>()
                .eq(UniversityFavorite::getUserId, userId)
                .eq(UniversityFavorite::getUniversityId, universityId));
    }

    @Override
    public PageResult<UniversityVO> page(long page, long size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<UniversityFavorite> favoritePage = favoriteMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<UniversityFavorite>()
                        .eq(UniversityFavorite::getUserId, userId)
                        .orderByDesc(UniversityFavorite::getCreatedAt));

        List<Long> ids = favoritePage.getRecords().stream()
                .map(UniversityFavorite::getUniversityId).toList();
        if (ids.isEmpty()) {
            return PageResult.of(favoritePage, List.of());
        }

        Map<Long, University> universityMap = universityMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(University::getId, Function.identity()));

        List<UniversityVO> vos = favoritePage.getRecords().stream()
                .map(f -> universityMap.get(f.getUniversityId()))
                .filter(Objects::nonNull)
                .map(this::toVO)
                .toList();
        return PageResult.of(favoritePage, vos);
    }

    private UniversityVO toVO(University university) {
        UniversityVO vo = new UniversityVO();
        BeanUtils.copyProperties(university, vo);
        return vo;
    }
}
