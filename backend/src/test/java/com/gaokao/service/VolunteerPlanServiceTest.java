package com.gaokao.service;

import com.gaokao.common.Result;
import com.gaokao.dto.VolunteerPlanDTO;
import com.gaokao.entity.VolunteerPlan;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.mapper.VolunteerItemMapper;
import com.gaokao.mapper.VolunteerPlanMapper;
import com.gaokao.security.LoginUser;
import com.gaokao.service.impl.VolunteerPlanServiceImpl;
import com.gaokao.vo.VolunteerPlanVO;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VolunteerPlanServiceTest {

    @Mock
    private VolunteerPlanMapper planMapper;
    @Mock
    private VolunteerItemMapper itemMapper;
    @Mock
    private UniversityMapper universityMapper;
    @Mock
    private MajorMapper majorMapper;

    private VolunteerPlanService planService;

    @BeforeEach
    void setUp() {
        planService = new VolunteerPlanServiceImpl(planMapper, itemMapper, universityMapper, majorMapper);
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
        p.setName("方案" + id);
        return p;
    }

    @Test
    @DisplayName("创建志愿方案绑定当前用户")
    void createPlan() {
        loginAs(1L, "userA");
        VolunteerPlanDTO dto = new VolunteerPlanDTO();
        dto.setName("我的方案");
        dto.setProvince("四川");
        dto.setYear(2024);
        dto.setSubjectType("物理类");
        dto.setCandidateScore(606);
        dto.setCandidateRank(9200);

        planService.create(dto);

        ArgumentCaptor<VolunteerPlan> captor = ArgumentCaptor.forClass(VolunteerPlan.class);
        verify(planMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
        assertEquals("我的方案", captor.getValue().getName());
    }

    @Test
    @DisplayName("查询自己的方案列表")
    void listOwnPlans() {
        loginAs(1L, "userA");
        when(planMapper.selectList(any())).thenReturn(List.of(plan(1L, 1L), plan(2L, 1L)));
        when(itemMapper.selectList(any())).thenReturn(List.of());

        List<VolunteerPlanVO> result = planService.list();
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("用户 A 无法读取用户 B 的方案")
    void cannotReadOthersPlan() {
        when(planMapper.selectById(100L)).thenReturn(plan(100L, 2L)); // 用户 B 的方案
        loginAs(1L, "userA");

        BusinessException ex = assertThrows(BusinessException.class, () -> planService.detail(100L));
        assertEquals(Result.CODE_FORBIDDEN, ex.getCode());
    }

    @Test
    @DisplayName("用户 A 无法修改用户 B 的方案")
    void cannotUpdateOthersPlan() {
        when(planMapper.selectById(100L)).thenReturn(plan(100L, 2L));
        loginAs(1L, "userA");

        VolunteerPlanDTO dto = new VolunteerPlanDTO();
        dto.setName("篡改");
        BusinessException ex = assertThrows(BusinessException.class, () -> planService.update(100L, dto));
        assertEquals(Result.CODE_FORBIDDEN, ex.getCode());
    }

    @Test
    @DisplayName("用户 A 无法删除用户 B 的方案")
    void cannotDeleteOthersPlan() {
        when(planMapper.selectById(100L)).thenReturn(plan(100L, 2L));
        loginAs(1L, "userA");

        BusinessException ex = assertThrows(BusinessException.class, () -> planService.delete(100L));
        assertEquals(Result.CODE_FORBIDDEN, ex.getCode());
    }

    @Test
    @DisplayName("用户 A 可以删除自己的方案")
    void deleteOwnPlan() {
        when(planMapper.selectById(1L)).thenReturn(plan(1L, 1L));
        loginAs(1L, "userA");

        planService.delete(1L);

        verify(planMapper).deleteById(1L);
    }
}
