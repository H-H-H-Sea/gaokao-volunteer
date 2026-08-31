package com.gaokao.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gaokao.vo.UniversityVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

/**
 * 院校详情缓存服务。
 *
 * <p>采用 Cache Aside 模式：命中直接返回，未命中查 MySQL 后回填。</p>
 * <p>防穿透：对不存在的院校缓存空值（短 TTL）。</p>
 * <p>防击穿：对热点 key 使用 SETNX 互斥锁重建（本实现仅用于演示治理思路）。</p>
 * <p>防雪崩：TTL 增加随机抖动。</p>
 * <p>Redis 故障降级：所有 Redis 操作吞掉异常，自动直查 MySQL，保证接口可用。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UniversityCacheService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final CacheProperties props;
    private final CacheStats stats;

    /**
     * 读取院校详情（带缓存）。
     *
     * @param id     院校 ID
     * @param loader 数据库加载函数，返回 null 表示不存在
     */
    public UniversityVO getOrLoad(Long id, Function<Long, UniversityVO> loader) {
        String detailKey = RedisKeyConstants.universityDetail(id);
        String nullKey = RedisKeyConstants.universityNull(id);

        // 1. 查正常缓存
        String cached = safeGet(detailKey);
        if (cached != null) {
            try {
                stats.recordHit();
                return objectMapper.readValue(cached, UniversityVO.class);
            } catch (Exception e) {
                log.warn("缓存反序列化失败，删除脏数据 key={}", detailKey);
                safeDelete(detailKey);
            }
        }

        // 2. 查空值缓存（防穿透）
        if (safeGet(nullKey) != null) {
            stats.recordNullHit();
            return null;
        }

        // 3. 未命中
        stats.recordMiss();
        return rebuildWithLock(id, detailKey, nullKey, loader);
    }

    /**
     * 删除院校缓存（缓存一致性：更新 DB 后调用）。
     */
    public void evict(Long id) {
        safeDelete(RedisKeyConstants.universityDetail(id));
        safeDelete(RedisKeyConstants.universityNull(id));
    }

    // ------------------------------------------------------------------
    // 缓存重建（防击穿：互斥锁）
    // ------------------------------------------------------------------
    private UniversityVO rebuildWithLock(Long id, String detailKey, String nullKey,
                                         Function<Long, UniversityVO> loader) {
        String lockKey = RedisKeyConstants.universityLock(id);
        if (tryLock(lockKey)) {
            try {
                // double-check：拿到锁后再次查缓存，避免重复查库
                String cached = safeGet(detailKey);
                if (cached != null) {
                    try {
                        return objectMapper.readValue(cached, UniversityVO.class);
                    } catch (Exception e) {
                        safeDelete(detailKey);
                    }
                }
                if (safeGet(nullKey) != null) {
                    return null;
                }

                UniversityVO vo = loader.apply(id);
                if (vo != null) {
                    safeSet(detailKey, serialize(vo), jitteredTtl(props.getUniversityDetailTtl()));
                } else {
                    safeSet(nullKey, "1", props.getUniversityNullTtl());
                }
                return vo;
            } finally {
                safeDelete(lockKey);
            }
        }
        // 未抢到锁：短暂等待后重试
        sleepQuietly(props.getLockRetryMillis());
        return getOrLoad(id, loader);
    }

    // ------------------------------------------------------------------
    // 工具方法（Redis 故障降级）
    // ------------------------------------------------------------------
    private boolean tryLock(String key) {
        try {
            Boolean ok = redisTemplate.opsForValue().setIfAbsent(key, "1", props.getLockTtl());
            return Boolean.TRUE.equals(ok);
        } catch (Exception e) {
            // Redis 不可用时降级：不锁，直接加载
            return true;
        }
    }

    private String safeGet(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis 读取失败，降级直查 MySQL：{}", e.getMessage());
            return null;
        }
    }

    private void safeSet(String key, String value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
        } catch (Exception e) {
            log.warn("Redis 写入失败：{}", e.getMessage());
        }
    }

    private void safeDelete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis 删除失败：{}", e.getMessage());
        }
    }

    private String serialize(UniversityVO vo) {
        try {
            return objectMapper.writeValueAsString(vo);
        } catch (Exception e) {
            throw new IllegalStateException("序列化失败", e);
        }
    }

    private Duration jitteredTtl(Duration base) {
        long jitterMillis = ThreadLocalRandom.current().nextLong(props.getTtlJitter().toMillis() + 1);
        return base.plus(Duration.ofMillis(jitterMillis));
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
