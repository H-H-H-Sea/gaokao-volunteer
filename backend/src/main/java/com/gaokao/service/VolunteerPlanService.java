package com.gaokao.service;

import com.gaokao.dto.VolunteerPlanDTO;
import com.gaokao.vo.VolunteerPlanVO;

import java.util.List;

public interface VolunteerPlanService {

    VolunteerPlanVO create(VolunteerPlanDTO dto);

    List<VolunteerPlanVO> list();

    VolunteerPlanVO detail(Long id);

    VolunteerPlanVO update(Long id, VolunteerPlanDTO dto);

    void delete(Long id);
}
