package com.gaokao.service;

import com.gaokao.common.PageResult;
import com.gaokao.query.UniversityQuery;
import com.gaokao.vo.UniversityVO;

public interface UniversityService {

    PageResult<UniversityVO> page(UniversityQuery query);

    UniversityVO detail(Long id);
}
