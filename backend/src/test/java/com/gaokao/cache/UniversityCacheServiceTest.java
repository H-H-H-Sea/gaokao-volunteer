package com.gaokao.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gaokao.vo.UniversityVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UniversityCacheServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private CacheProperties props;
    private CacheStats stats;
    private UniversityCacheService service;

    @BeforeEach
    void setUp() {
        props = new CacheProperties();
        props.setTtlJitter(Duration.ZERO); // 测试关闭抖动，便于 TTL 断言
        stats = new CacheStats();
        service = new UniversityCacheService(redisTemplate, objectMapper, props, stats);
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    private UniversityVO university(Long id, String name) {
        UniversityVO vo = new UniversityVO();
        vo.setId(id);
        vo.setName(name);
        return vo;
    }

    @Test
    @DisplayName("1. 首次查询 cache miss，访问 DB 并回填缓存")
    void firstQueryMiss() {
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(true);

        UniversityVO vo = university(1L, "测试大学");
        AtomicInteger count = new AtomicInteger();
        Function<Long, UniversityVO> loader = id -> {
            count.incrementAndGet();
            return vo;
        };

        UniversityVO result = service.getOrLoad(1L, loader);

        assertEquals("测试大学", result.getName());
        assertEquals(1, count.get());
        assertEquals(1, stats.getMisses());
        verify(valueOperations).set(eq("gaokao:university:detail:1"), anyString(), any());
    }

    @Test
    @DisplayName("2. 第二次查询 cache hit，不访问 DB")
    void secondQueryHit() throws Exception {
        UniversityVO vo = university(1L, "测试大学");
        String json = objectMapper.writeValueAsString(vo);
        when(valueOperations.get("gaokao:university:detail:1")).thenReturn(json);

        AtomicInteger count = new AtomicInteger();
        Function<Long, UniversityVO> loader = id -> {
            count.incrementAndGet();
            return vo;
        };

        UniversityVO result = service.getOrLoad(1L, loader);

        assertEquals("测试大学", result.getName());
        assertEquals(0, count.get());
        assertEquals(1, stats.getHits());
    }

    @Test
    @DisplayName("3. 不存在院校产生空值缓存")
    void missingUniversityCachesNull() {
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(true);

        AtomicInteger count = new AtomicInteger();
        Function<Long, UniversityVO> loader = id -> {
            count.incrementAndGet();
            return null;
        };

        UniversityVO result = service.getOrLoad(1L, loader);

        assertNull(result);
        assertEquals(1, count.get());
        verify(valueOperations).set(eq("gaokao:university:null:1"), eq("1"), any());
    }

    @Test
    @DisplayName("4. 第二次查询不存在院校命中空值缓存，不访问 DB")
    void secondMissingQueryHitsNullCache() {
        when(valueOperations.get("gaokao:university:detail:1")).thenReturn(null);
        when(valueOperations.get("gaokao:university:null:1")).thenReturn("1");

        AtomicInteger count = new AtomicInteger();
        Function<Long, UniversityVO> loader = id -> {
            count.incrementAndGet();
            return null;
        };

        UniversityVO result = service.getOrLoad(1L, loader);

        assertNull(result);
        assertEquals(0, count.get());
        assertEquals(1, stats.getNullHits());
    }

    @Test
    @DisplayName("5. 正常缓存 TTL 为 30 分钟")
    void normalTtlEffective() {
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(true);

        service.getOrLoad(1L, id -> university(id, "测试大学"));

        ArgumentCaptor<Duration> captor = ArgumentCaptor.forClass(Duration.class);
        verify(valueOperations).set(eq("gaokao:university:detail:1"), anyString(), captor.capture());
        assertEquals(Duration.ofMinutes(30), captor.getValue());
    }

    @Test
    @DisplayName("6. 空值缓存 TTL 短于正常缓存 TTL")
    void nullTtlShorterThanNormalTtl() {
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(true);

        service.getOrLoad(1L, id -> university(id, "存在"));
        service.getOrLoad(999L, id -> null);

        ArgumentCaptor<Duration> captor = ArgumentCaptor.forClass(Duration.class);
        verify(valueOperations, times(2)).set(anyString(), anyString(), captor.capture());
        Duration nullTtl = captor.getAllValues().stream()
                .filter(d -> d.compareTo(Duration.ofMinutes(30)) < 0)
                .findFirst()
                .orElse(null);
        assertNotNull(nullTtl);
        assertEquals(Duration.ofMinutes(3), nullTtl);
    }

    @Test
    @DisplayName("7. 删除缓存后重新访问 MySQL")
    void evictReloadsFromDb() {
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(true);

        AtomicInteger count = new AtomicInteger();
        Function<Long, UniversityVO> loader = id -> {
            count.incrementAndGet();
            return university(id, "测试大学");
        };

        service.getOrLoad(1L, loader);
        service.evict(1L);
        service.getOrLoad(1L, loader);

        assertEquals(2, count.get());
        verify(redisTemplate, atLeastOnce()).delete(anyString());
    }

    @Test
    @DisplayName("8. Redis 不可用时降级直查 MySQL")
    void redisDownFallbackToDb() {
        when(redisTemplate.opsForValue()).thenThrow(new RuntimeException("Redis down"));

        AtomicInteger count = new AtomicInteger();
        Function<Long, UniversityVO> loader = id -> {
            count.incrementAndGet();
            return university(id, "测试大学");
        };

        UniversityVO result = service.getOrLoad(1L, loader);

        assertEquals("测试大学", result.getName());
        assertEquals(1, count.get());
        assertTrue(count.get() >= 1);
    }
}
