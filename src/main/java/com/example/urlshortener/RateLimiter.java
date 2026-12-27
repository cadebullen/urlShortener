package com.example.urlshortener;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/** Counts requests per visitor in Redis. DemoConfig puts it in front of the API. */
@Component
public class RateLimiter implements HandlerInterceptor {
    // One step, so a counter can never be left without an expiry
    private static final RedisScript<Long> COUNT = new DefaultRedisScript<>(
            "local n = redis.call('INCR', KEYS[1]) " +
            "if n == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end " +
            "return n", Long.class);

    private final StringRedisTemplate redisTemplate;
    private final DemoSettings settings;

    public RateLimiter(StringRedisTemplate redisTemplate, DemoSettings settings) {
        this.redisTemplate = redisTemplate;
        this.settings = settings;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (request.getMethod().equals("OPTIONS")) {
            return true;
        }
        boolean create = request.getMethod().equals("POST");
        String visitor = visitor(request);
        boolean allowed = create
                ? within("create:" + visitor, settings.getCreatesPerMinute(), 60)
                        && within("create:all", settings.getCreatesPerDay(), 86_400)
                : within("read:" + visitor, settings.getReadsPerMinute(), 60);
        if (!allowed) {
            response.setStatus(429);
        }
        return allowed;
    }

    private String visitor(HttpServletRequest request) {
        String header = settings.getClientIpHeader();
        String address = header.isEmpty() ? null : request.getHeader(header);
        return address == null || address.isBlank() ? request.getRemoteAddr() : address.trim();
    }

    private boolean within(String name, int limit, int seconds) {
        // The colon keeps these keys apart from short codes, which have none
        Long count = redisTemplate.execute(COUNT, List.of("limit:" + name), String.valueOf(seconds));
        return count != null && count <= limit;
    }
}
