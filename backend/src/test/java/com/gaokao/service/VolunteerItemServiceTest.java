package com.gaokao.service;

import com.gaokao.common.Result;
import com.gaokao.dto.VolunteerItemDTO;
import com.gaokao.dto.VolunteerItemUpdateDTO;
import com.gaokao.entity.University;
import com.gaokao.entity.VolunteerItem;
import com.gaokao.entity.VolunteerPlan;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.mapper.VolunteerItemMapper;
import com.gaokao.mapper.VolunteerPlanMapper;
import com.gaokao.security.LoginUser;
import com.gaokao.service.impl.VolunteerItemServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VolunteerItemServiceTest {

    @Mock
    private VolunteerPlanMapper planMapper;
    @Mock
    private VolunteerItemMapper itemMapper;
    @Mock
    private UniversityMapper universityMapper;
    @Mock
    private MajorMapper majorMapper;

    private VolunteerItemService itemService;

    @BeforeEach
    void setUp() {
        itemService = new VolunteerItemServiceImpl(planMapper, itemMapper, universityMapper, majorMapper);
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(Long userId, String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new LoginUser(userId, username), null, List.of()));
    }

    private VolunteerPlan plan(Long id, Long userId) {
        VolunteerPlan p = new VolunteerPlan();
        p.setId(id);
        p.setUserId(userId);
        return p;
    }

    private VolunteerItem item(Long id, Long planId) {
        VolunteerItem it = new VolunteerItem();
        it.setId(id);
        it.setPlanId(planId);
        it.setUniversityId(10L);
        it.setRiskLevel("STABLE");
        it.setSortOrder(1);
        return it;
    }

    @Test
    @DisplayName("添加志愿项自动分配排序号")
    void addItemAssignsSortOrder() {
        loginAs(1L, "userA");
        when(planMapper.selectById(1L)).thenReturn(plan(1L, 1L));
        when(universityMapper.selectById(10L)).thenReturn(new University());
        when(itemMapper.selectList(any())).thenReturn(List.of());

        VolunteerItemDTO dto = new VolunteerItemDTO();
        dto.setUniversityId(10L);
        dto.setRiskLevel("STABLE");
        dto.setRecommendationScore(82);

        itemService.add(1L, dto);

        ArgumentCaptor<VolunteerItem> captor = ArgumentCaptor.forClass(VolunteerItem.class);
        verify(itemMapper).insert(captor.capture());
        assertEquals(1, captor.getValue().getSortOrder());
        assertEquals(82, captor.getValue().getRecommendationScore());
    }

    @Test
    @DisplayName("调整志愿项排序号")
    void updateSortOrder() {
        loginAs(1L, "userA");
        when(planMapper.selectById(1L)).thenReturn(plan(1L, 1L));
        when(itemMapper.selectById(5L)).thenReturn(item(5L, 1L));

        VolunteerItemUpdateDTO dto = new VolunteerItemUpdateDTO();
        dto.setSortOrder(3);

        itemService.update(1L, 5L, dto);

        ArgumentCaptor<VolunteerItem> captor = ArgumentCaptor.forClass(VolunteerItem.class);
        verify(itemMapper).updateById(captor.capture());
        assertEquals(3, captor.getValue().getSortOrder());
    }

    @Test
    @DisplayName("删除志愿项")
    void removeItem() {
        loginAs(1L, "userA");
        when(planMapper.selectById(1L)).thenReturn(plan(1L, 1L));
        when(itemMapper.selectById(5L)).thenReturn(item(5L, 1L));

        itemService.remove(1L, 5L);

        verify(itemMapper).deleteById(5L);
    }

    @Test
    @DisplayName("用户 A 无法向用户 B 的方案添加志愿项")
    void cannotAddItemToOthersPlan() {
        when(planMapper.selectById(2L)).thenReturn(plan(2L, 2L)); // 用户 B 的方案
        loginAs(1L, "userA");

        VolunteerItemDTO dto = new VolunteerItemDTO();
        dto.setUniversityId(10L);
        dto.setRiskLevel("STABLE");

        BusinessException ex = assertThrows(BusinessException.class, () -> itemService.add(2L, dto));
        assertEquals(Result.CODE_FORBIDDEN, ex.getCode());
    }
}
