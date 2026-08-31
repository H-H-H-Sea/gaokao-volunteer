package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.entity.University;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.query.UniversityQuery;
import com.gaokao.service.UniversityService;
import com.gaokao.vo.UniversityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UniversityServiceImpl implements UniversityService {

    private final UniversityMapper universityMapper;

    @Override
    public PageResult<UniversityVO> page(UniversityQuery query) {
        LambdaQueryWrapper<University> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getKeyword()), University::getName, query.getKeyword());
        wrapper.eq(StringUtils.hasText(query.getProvince()), University::getProvince, query.getProvince());
        wrapper.eq(StringUtils.hasText(query.getLevel()), University::getLevel, query.getLevel());
        wrapper.eq(StringUtils.hasText(query.getType()), University::getType, query.getType());
        wrapper.orderByAsc(University::getId);

        Page<University> page = universityMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<UniversityVO> records = page.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(page, records);
    }

    @Override
    public UniversityVO detail(Long id) {
        University university = universityMapper.selectById(id);
        if (university == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "院校不存在");
        }
        return toVO(university);
    }

    private UniversityVO toVO(University entity) {
        UniversityVO vo = new UniversityVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
