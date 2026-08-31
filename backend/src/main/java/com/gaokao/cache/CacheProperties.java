package com.gaokao.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 缓存集中配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "gaokao.cache")
public class CacheProperties {

    /** 院校详情正常缓存 TTL（30 分钟） */
    private Duration universityDetailTtl = Duration.ofMinutes(30);

    /** 院校详情空值缓存 TTL（3 分钟，防穿透） */
    private Duration universityNullTtl = Duration.ofMinutes(3);

    /** TTL 随机抖动上限（防雪崩，0~5 分钟） */
    private Duration ttlJitter = Duration.ofMinutes(5);

    /** 互斥锁 TTL（防击穿，防止死锁） */
    private Duration lockTtl = Duration.ofSeconds(10);

    /** 未抢到锁时重试等待毫秒数 */
    private long lockRetryMillis = 50;
}
