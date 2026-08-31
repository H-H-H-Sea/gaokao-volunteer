package com.gaokao.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置。
 * secret 通过环境变量注入，不硬编码进 Git。
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** 签名密钥（HS256，至少 32 字节），由 application-local.yml 提供真实值 */
    private String secret;

    /** 过期时间（毫秒），默认 24 小时 */
    private long expiration = 24 * 60 * 60 * 1000L;
}
