package com.gaokao.service;

import com.gaokao.common.PageResult;
import com.gaokao.query.MajorQuery;
import com.gaokao.vo.MajorVO;

public interface MajorService {

    PageResult<MajorVO> page(MajorQuery query);

    MajorVO detail(Long id);
}
