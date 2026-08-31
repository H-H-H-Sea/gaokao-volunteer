package com.gaokao.service;

import com.gaokao.query.EquivalentRankQuery;
import com.gaokao.vo.EquivalentRankResult;

public interface EquivalentRankService {

    EquivalentRankResult convert(EquivalentRankQuery query);
}
