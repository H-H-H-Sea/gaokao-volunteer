package com.gaokao.service;

import com.gaokao.dto.LoginRequestDTO;
import com.gaokao.dto.RegisterRequestDTO;
import com.gaokao.vo.LoginResponseVO;
import com.gaokao.vo.UserVO;

public interface AuthService {

    UserVO register(RegisterRequestDTO dto);

    LoginResponseVO login(LoginRequestDTO dto);

    UserVO me();
}
