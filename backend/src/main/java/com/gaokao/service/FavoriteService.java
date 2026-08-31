package com.gaokao.service;

import com.gaokao.common.PageResult;
import com.gaokao.vo.UniversityVO;

public interface FavoriteService {

    void add(Long universityId);

    void remove(Long universityId);

    PageResult<UniversityVO> page(long page, long size);
}
