package com.gaokao.service;

import com.gaokao.common.Result;
import com.gaokao.dto.RecommendationHistoryRequestDTO;
import com.gaokao.entity.RecommendationHistory;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.RecommendationHistoryMapper;
import com.gaokao.security.LoginUser;
import com.gaokao.service.impl.RecommendationHistoryServiceImpl;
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
class RecommendationHistoryServiceTest {

    @Mock
    private RecommendationHistoryMapper historyMapper;

    private RecommendationHistoryService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationHistoryServiceImpl(historyMapper);
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(Long userId, String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new LoginUser(userId, username), null, List.of()));
    }

    private RecommendationHistoryRequestDTO dto() {
        RecommendationHistoryRequestDTO dto = new RecommendationHistoryRequestDTO();
        dto.setRecommendationType("UNIVERSITY");
        dto.setProvince("四川");
        dto.setYear(2023);
        dto.setCandidateRank(9200);
        dto.setRequestSnapshot("{\"rank\":9200}");
        dto.setResultSnapshot("[]");
        return dto;
    }

    private RecommendationHistory history(Long id, Long userId) {
        RecommendationHistory h = new RecommendationHistory();
        h.setId(id);
        h.setUserId(userId);
        h.setRecommendationType("UNIVERSITY");
        return h;
    }

    @Test
    @DisplayName("19. 推荐历史保存绑定当前用户")
    void saveBindsCurrentUser() {
        loginAs(1L, "userA");
        service.save(dto());

        ArgumentCaptor<RecommendationHistory> captor = ArgumentCaptor.forClass(RecommendationHistory.class);
        verify(historyMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
    }

    @Test
    @DisplayName("20. 查询自己的推荐历史")
    void listOwnHistory() {
        loginAs(1L, "userA");
        when(historyMapper.selectList(any())).thenReturn(List.of(history(1L, 1L)));
        assertEquals(1, service.list().size());
    }

    @Test
    @DisplayName("21. 用户 A 无法读取用户 B 的推荐历史")
    void cannotReadOthersHistory() {
        when(historyMapper.selectById(100L)).thenReturn(history(100L, 2L));
        loginAs(1L, "userA");
        BusinessException ex = assertThrows(BusinessException.class, () -> service.detail(100L));
        assertEquals(Result.CODE_FORBIDDEN, ex.getCode());
    }

    @Test
    @DisplayName("22. 删除自己的推荐历史")
    void deleteOwnHistory() {
        when(historyMapper.selectById(1L)).thenReturn(history(1L, 1L));
        loginAs(1L, "userA");
        service.delete(1L);
        verify(historyMapper).deleteById(1L);
    }

    @Test
    @DisplayName("23. 用户 A 无法删除用户 B 的推荐历史")
    void cannotDeleteOthersHistory() {
        when(historyMapper.selectById(100L)).thenReturn(history(100L, 2L));
        loginAs(1L, "userA");
        BusinessException ex = assertThrows(BusinessException.class, () -> service.delete(100L));
        assertEquals(Result.CODE_FORBIDDEN, ex.getCode());
    }
}
