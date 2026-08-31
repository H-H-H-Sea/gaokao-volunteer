package com.gaokao.cache;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 简单缓存统计：区分 cache hit / cache miss / null cache hit。
 * 后续可接入监控，当前仅提供计数能力。
 */
@Component
public class CacheStats {

    private final AtomicLong hits = new AtomicLong();
    private final AtomicLong misses = new AtomicLong();
    private final AtomicLong nullHits = new AtomicLong();

    public void recordHit() {
        hits.incrementAndGet();
    }

    public void recordMiss() {
        misses.incrementAndGet();
    }

    public void recordNullHit() {
        nullHits.incrementAndGet();
    }

    public long getHits() {
        return hits.get();
    }

    public long getMisses() {
        return misses.get();
    }

    public long getNullHits() {
        return nullHits.get();
    }
}
