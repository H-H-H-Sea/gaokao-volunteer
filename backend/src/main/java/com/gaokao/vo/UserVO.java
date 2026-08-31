package com.gaokao.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户视图对象（不含 password）。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private String status;
    private LocalDateTime createdAt;
}
