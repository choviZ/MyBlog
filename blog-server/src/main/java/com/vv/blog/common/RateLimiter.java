package com.vv.blog.common;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的内存滑动窗口限流器。key 通常是 IP。
 * 不依赖 Redis，适合单机场景；不做主动清理，依赖懒重置。
 */
@Component
public class RateLimiter {

    private final ConcurrentHashMap<String, long[]> windows = new ConcurrentHashMap<>();

    /**
     * @param key      限流键（如 IP）
     * @param maxCount 窗口内最大次数
     * @param windowMs 窗口大小（毫秒）
     * @return true 允许通过，false 超限
     */
    public boolean tryAcquire(String key, int maxCount, long windowMs) {
        if (key == null || key.isEmpty()) {
            return true;
        }
        long now = System.currentTimeMillis();
        long[] state = windows.computeIfAbsent(key, k -> new long[]{now, 0L});
        synchronized (state) {
            if (now - state[0] > windowMs) {
                state[0] = now;
                state[1] = 1L;
                return true;
            }
            state[1]++;
            return state[1] <= maxCount;
        }
    }
}
