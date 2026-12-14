package com.jira.demo.security;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DemoRateLimiter {

    private static final int MAX_PER_HOUR = 3;
    private final Map<String, Deque<Instant>> buckets = new ConcurrentHashMap<>();

    public boolean tryAcquire(String ip) {
        Instant now = Instant.now();
        Deque<Instant> q = buckets.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty()
                    && q.peekFirst().isBefore(now.minus(Duration.ofHours(1)))) {
                q.pollFirst();
            }
            if (q.size() >= MAX_PER_HOUR) return false;
            q.addLast(now);
            return true;
        }
    }
}
