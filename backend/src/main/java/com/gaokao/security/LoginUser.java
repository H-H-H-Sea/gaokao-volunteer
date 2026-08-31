package com.gaokao.security;

/**
 * 当前登录用户（作为 SecurityContext 中的 principal）。
 */
public record LoginUser(Long userId, String username) {
}
