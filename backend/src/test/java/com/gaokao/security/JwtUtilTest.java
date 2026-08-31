package com.gaokao.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("test-secret-key-0123456789abcdef0123456789abcdef");
        props.setExpiration(3600000L);
        jwtUtil = new JwtUtil(props);
    }

    @Test
    @DisplayName("生成并解析 JWT，能取回 userId 与 username")
    void generateAndParse() {
        String token = jwtUtil.generateToken(42L, "alice");
        LoginUser user = jwtUtil.parse(token);
        assertEquals(42L, user.userId());
        assertEquals("alice", user.username());
    }

    @Test
    @DisplayName("非法 JWT 解析失败")
    void invalidTokenThrows() {
        assertThrows(Exception.class, () -> jwtUtil.parse("not-a-valid-token"));
    }

    @Test
    @DisplayName("过期 JWT 解析失败")
    void expiredTokenThrows() {
        JwtProperties expiredProps = new JwtProperties();
        expiredProps.setSecret("test-secret-key-0123456789abcdef0123456789abcdef");
        expiredProps.setExpiration(-1000L); // 已过期
        JwtUtil expiredUtil = new JwtUtil(expiredProps);
        String token = expiredUtil.generateToken(1L, "alice");
        assertThrows(Exception.class, () -> jwtUtil.parse(token));
    }
}
