package com.gaokao.service;

import com.gaokao.dto.VolunteerItemDTO;
import com.gaokao.dto.VolunteerItemUpdateDTO;
import com.gaokao.vo.VolunteerItemVO;

public interface VolunteerItemService {

    VolunteerItemVO add(Long planId, VolunteerItemDTO dto);

    VolunteerItemVO update(Long planId, Long itemId, VolunteerItemUpdateDTO dto);

    void remove(Long planId, Long itemId);
}
