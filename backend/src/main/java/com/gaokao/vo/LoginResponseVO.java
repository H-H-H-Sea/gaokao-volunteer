package com.gaokao.vo;

import lombok.Data;

/**
 * 登录响应：JWT + 基础用户信息。
 */
@Data
public class LoginResponseVO {

    private String token;
    private Long userId;
    private String username;
    private String nickname;
}
