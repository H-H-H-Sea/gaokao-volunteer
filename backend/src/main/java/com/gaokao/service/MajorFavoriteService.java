package com.gaokao.service;

import com.gaokao.common.PageResult;
import com.gaokao.vo.MajorFavoriteVO;

public interface MajorFavoriteService {

    void add(Long universityId, Long majorId);

    void remove(Long universityId, Long majorId);

    PageResult<MajorFavoriteVO> page(long page, long size);
}
