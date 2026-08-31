package com.gaokao.service;

import com.gaokao.common.Result;
import com.gaokao.entity.Major;
import com.gaokao.entity.MajorFavorite;
import com.gaokao.entity.University;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.MajorFavoriteMapper;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.security.LoginUser;
import com.gaokao.service.impl.MajorFavoriteServiceImpl;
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
class MajorFavoriteServiceTest {

    @Mock
    private MajorFavoriteMapper majorFavoriteMapper;
    @Mock
    private UniversityMapper universityMapper;
    @Mock
    private MajorMapper majorMapper;

    private MajorFavoriteService service;

    @BeforeEach
    void setUp() {
        service = new MajorFavoriteServiceImpl(majorFavoriteMapper, universityMapper, majorMapper);
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(Long userId, String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new LoginUser(userId, username), null, List.of()));
    }

    @Test
    @DisplayName("15. 专业收藏成功")
    void addSuccess() {
        loginAs(1L, "userA");
        when(universityMapper.selectById(13L)).thenReturn(new University());
        when(majorMapper.selectById(1L)).thenReturn(new Major());
        when(majorFavoriteMapper.selectCount(any())).thenReturn(0L);

        service.add(13L, 1L);

        ArgumentCaptor<MajorFavorite> captor = ArgumentCaptor.forClass(MajorFavorite.class);
        verify(majorFavoriteMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
        assertEquals(13L, captor.getValue().getUniversityId());
        assertEquals(1L, captor.getValue().getMajorId());
    }

    @Test
    @DisplayName("16. 重复专业收藏失败")
    void duplicateFavoriteFails() {
        loginAs(1L, "userA");
        when(universityMapper.selectById(13L)).thenReturn(new University());
        when(majorMapper.selectById(1L)).thenReturn(new Major());
        when(majorFavoriteMapper.selectCount(any())).thenReturn(1L);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.add(13L, 1L));
        assertEquals(Result.CODE_BAD_REQUEST, ex.getCode());
    }

    @Test
    @DisplayName("17. 取消专业收藏")
    void removeSuccess() {
        loginAs(1L, "userA");
        service.remove(13L, 1L);
        verify(majorFavoriteMapper).delete(any());
    }

    @Test
    @DisplayName("18. 专业收藏绑定当前登录用户")
    void favoriteScopedToCurrentUser() {
        loginAs(1L, "userA");
        when(universityMapper.selectById(13L)).thenReturn(new University());
        when(majorMapper.selectById(1L)).thenReturn(new Major());
        when(majorFavoriteMapper.selectCount(any())).thenReturn(0L);

        service.add(13L, 1L);

        ArgumentCaptor<MajorFavorite> captor = ArgumentCaptor.forClass(MajorFavorite.class);
        verify(majorFavoriteMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
    }
}
