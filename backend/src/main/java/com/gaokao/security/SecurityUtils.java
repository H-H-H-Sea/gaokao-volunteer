package com.gaokao.security;

import com.gaokao.common.Result;
import com.gaokao.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 统一当前用户获取工具。业务代码通过它获取 currentUserId，禁止从前端直接传 userId。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser.userId();
        }
        throw new BusinessException(Result.CODE_UNAUTHORIZED, "未登录或登录已过期");
    }
}
