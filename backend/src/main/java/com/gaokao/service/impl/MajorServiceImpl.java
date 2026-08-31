package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.entity.Major;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.query.MajorQuery;
import com.gaokao.service.MajorService;
import com.gaokao.vo.MajorVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {

    private final MajorMapper majorMapper;

    @Override
    public PageResult<MajorVO> page(MajorQuery query) {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getKeyword()), Major::getName, query.getKeyword());
        wrapper.eq(StringUtils.hasText(query.getCategory()), Major::getCategory, query.getCategory());
        wrapper.orderByAsc(Major::getId);

        Page<Major> page = majorMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<MajorVO> records = page.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(page, records);
    }

    @Override
    public MajorVO detail(Long id) {
        Major major = majorMapper.selectById(id);
        if (major == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "专业不存在");
        }
        return toVO(major);
    }

    private MajorVO toVO(Major entity) {
        MajorVO vo = new MajorVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
