package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.entity.Major;
import com.gaokao.entity.MajorFavorite;
import com.gaokao.entity.University;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.MajorFavoriteMapper;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.security.SecurityUtils;
import com.gaokao.service.MajorFavoriteService;
import com.gaokao.vo.MajorFavoriteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MajorFavoriteServiceImpl implements MajorFavoriteService {

    private final MajorFavoriteMapper majorFavoriteMapper;
    private final UniversityMapper universityMapper;
    private final MajorMapper majorMapper;

    @Override
    public void add(Long universityId, Long majorId) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (universityMapper.selectById(universityId) == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "院校不存在");
        }
        if (majorMapper.selectById(majorId) == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "专业不存在");
        }
        Long count = majorFavoriteMapper.selectCount(new LambdaQueryWrapper<MajorFavorite>()
                .eq(MajorFavorite::getUserId, userId)
                .eq(MajorFavorite::getUniversityId, universityId)
                .eq(MajorFavorite::getMajorId, majorId));
        if (count > 0) {
            throw new BusinessException(Result.CODE_BAD_REQUEST, "已收藏该专业");
        }
        MajorFavorite favorite = new MajorFavorite();
        favorite.setUserId(userId);
        favorite.setUniversityId(universityId);
        favorite.setMajorId(majorId);
        favorite.setCreatedAt(LocalDateTime.now());
        majorFavoriteMapper.insert(favorite);
    }

    @Override
    public void remove(Long universityId, Long majorId) {
        Long userId = SecurityUtils.getCurrentUserId();
        majorFavoriteMapper.delete(new LambdaQueryWrapper<MajorFavorite>()
                .eq(MajorFavorite::getUserId, userId)
                .eq(MajorFavorite::getUniversityId, universityId)
                .eq(MajorFavorite::getMajorId, majorId));
    }

    @Override
    public PageResult<MajorFavoriteVO> page(long page, long size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<MajorFavorite> favoritePage = majorFavoriteMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<MajorFavorite>()
                        .eq(MajorFavorite::getUserId, userId)
                        .orderByDesc(MajorFavorite::getCreatedAt));

        Map<Long, University> universityMap = fetchUniversities(favoritePage.getRecords());
        Map<Long, Major> majorMap = fetchMajors(favoritePage.getRecords());

        List<MajorFavoriteVO> vos = favoritePage.getRecords().stream().map(f -> {
            MajorFavoriteVO vo = new MajorFavoriteVO();
            vo.setUniversityId(f.getUniversityId());
            vo.setMajorId(f.getMajorId());
            vo.setCreatedAt(f.getCreatedAt());
            University u = universityMap.get(f.getUniversityId());
            Major m = majorMap.get(f.getMajorId());
            vo.setUniversityName(u != null ? u.getName() : null);
            vo.setMajorName(m != null ? m.getName() : null);
            return vo;
        }).toList();

        return PageResult.of(favoritePage, vos);
    }

    private Map<Long, University> fetchUniversities(List<MajorFavorite> favorites) {
        List<Long> ids = favorites.stream().map(MajorFavorite::getUniversityId).distinct().toList();
        if (ids.isEmpty()) return Map.of();
        return universityMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(University::getId, Function.identity()));
    }

    private Map<Long, Major> fetchMajors(List<MajorFavorite> favorites) {
        List<Long> ids = favorites.stream().map(MajorFavorite::getMajorId).distinct().toList();
        if (ids.isEmpty()) return Map.of();
        return majorMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Major::getId, Function.identity()));
    }
}
