package com.gaokao.service;

import com.gaokao.common.Result;
import com.gaokao.dto.LoginRequestDTO;
import com.gaokao.dto.RegisterRequestDTO;
import com.gaokao.entity.User;
import com.gaokao.exception.BusinessException;
import com.gaokao.mapper.UserMapper;
import com.gaokao.security.JwtProperties;
import com.gaokao.security.JwtUtil;
import com.gaokao.service.impl.AuthServiceImpl;
import com.gaokao.vo.LoginResponseVO;
import com.gaokao.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private AuthService authService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("test-secret-key-0123456789abcdef0123456789abcdef");
        authService = new AuthServiceImpl(userMapper, encoder, new JwtUtil(props));
    }

    @Test
    @DisplayName("注册成功")
    void registerSuccess() {
        when(userMapper.selectCount(any())).thenReturn(0L);
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setUsername("testuser");
        dto.setPassword("123456");
        dto.setConfirmPassword("123456");
        dto.setNickname("测试用户");

        UserVO vo = authService.register(dto);
        assertEquals("testuser", vo.getUsername());
    }

    @Test
    @DisplayName("用户名重复注册失败")
    void registerDuplicateUsernameFails() {
        when(userMapper.selectCount(any())).thenReturn(1L);
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setUsername("testuser");
        dto.setPassword("123456");
        dto.setConfirmPassword("123456");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(dto));
        assertEquals(Result.CODE_BAD_REQUEST, ex.getCode());
    }

    @Test
    @DisplayName("密码加密而非明文保存")
    void registerEncryptsPassword() {
        when(userMapper.selectCount(any())).thenReturn(0L);
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setUsername("testuser");
        dto.setPassword("123456");
        dto.setConfirmPassword("123456");

        authService.register(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();
        assertNotEquals("123456", saved.getPassword());
        assertTrue(encoder.matches("123456", saved.getPassword()));
        assertEquals(User.STATUS_NORMAL, saved.getStatus());
    }

    @Test
    @DisplayName("正确密码登录成功并返回 JWT")
    void loginSuccess() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword(encoder.encode("123456"));
        user.setNickname("测试");
        user.setStatus(User.STATUS_NORMAL);
        when(userMapper.selectOne(any())).thenReturn(user);

        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setUsername("testuser");
        dto.setPassword("123456");

        LoginResponseVO vo = authService.login(dto);
        assertEquals(1L, vo.getUserId());
        assertNotNull(vo.getToken());
    }

    @Test
    @DisplayName("错误密码登录失败")
    void loginWrongPasswordFails() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword(encoder.encode("123456"));
        user.setStatus(User.STATUS_NORMAL);
        when(userMapper.selectOne(any())).thenReturn(user);

        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setUsername("testuser");
        dto.setPassword("wrong-password");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(dto));
        assertEquals(Result.CODE_UNAUTHORIZED, ex.getCode());
    }
}
