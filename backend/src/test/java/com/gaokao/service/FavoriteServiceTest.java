package com.gaokao.service;

import com.gaokao.common.Result;
import com.gaokao.entity.University;
import com.gaokao.entity.UniversityFavorite;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.UniversityFavoriteMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.security.LoginUser;
import com.gaokao.service.impl.FavoriteServiceImpl;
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
class FavoriteServiceTest {

    @Mock
    private UniversityFavoriteMapper favoriteMapper;
    @Mock
    private UniversityMapper universityMapper;

    private FavoriteService favoriteService;

    @BeforeEach
    void setUp() {
        favoriteService = new FavoriteServiceImpl(favoriteMapper, universityMapper);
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
    @DisplayName("收藏成功")
    void addSuccess() {
        loginAs(1L, "userA");
        when(universityMapper.selectById(10L)).thenReturn(new University());
        when(favoriteMapper.selectCount(any())).thenReturn(0L);

        favoriteService.add(10L);

        ArgumentCaptor<UniversityFavorite> captor = ArgumentCaptor.forClass(UniversityFavorite.class);
        verify(favoriteMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
        assertEquals(10L, captor.getValue().getUniversityId());
    }

    @Test
    @DisplayName("重复收藏失败")
    void duplicateFavoriteFails() {
        loginAs(1L, "userA");
        when(universityMapper.selectById(10L)).thenReturn(new University());
        when(favoriteMapper.selectCount(any())).thenReturn(1L);

        BusinessException ex = assertThrows(BusinessException.class, () -> favoriteService.add(10L));
        assertEquals(Result.CODE_BAD_REQUEST, ex.getCode());
    }

    @Test
    @DisplayName("取消收藏")
    void removeSuccess() {
        loginAs(1L, "userA");
        favoriteService.remove(10L);
        verify(favoriteMapper).delete(any());
    }

    @Test
    @DisplayName("用户 A 收藏总是绑定当前登录用户（不从请求体取 userId）")
    void favoriteScopedToCurrentUser() {
        // 当前登录用户是 userA（id=1），即使想收藏，写入的 userId 也必须是 1
        loginAs(1L, "userA");
        when(universityMapper.selectById(10L)).thenReturn(new University());
        when(favoriteMapper.selectCount(any())).thenReturn(0L);

        favoriteService.add(10L);

        ArgumentCaptor<UniversityFavorite> captor = ArgumentCaptor.forClass(UniversityFavorite.class);
        verify(favoriteMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
    }
}
