package com.example.urlshortener;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service

public class UrlService {
    private static final Duration CACHE_TIME = Duration.ofDays(1);

    private final UrlRepository urlRepository;
    private final StringRedisTemplate redisTemplate;
    private final DemoSettings settings;
    private final String baseUrl;

    public UrlService(UrlRepository urlRepository, StringRedisTemplate redisTemplate, DemoSettings settings,
                      @Value("${app.base-url}") String baseUrl) {
        this.urlRepository = urlRepository;
        this.redisTemplate = redisTemplate;
        this.settings = settings;
        this.baseUrl = baseUrl;
    }

    public UrlDto shortenUrl (String originalUrl){
        // save to database first
        UrlMapping mapping = new UrlMapping();
        mapping.setOriginalUrl(originalUrl);
        if (settings.isEnabled()) {
            mapping.setExpiresAt(LocalDateTime.now().plusHours(settings.getLinkLifetimeHours()));
        }
        UrlMapping savedMapping = urlRepository.save(mapping);

        //convert database ID to base62
        String shortCode = Base62Encoder.encode(savedMapping.getId());

        // update the DB entry w/ short code
        savedMapping.setShortCode(shortCode);
        urlRepository.save(savedMapping);

        // cache the mapping in Redis
        cache(savedMapping);

        return new UrlDto(savedMapping.getId(), shortCode, baseUrl + "/api/" + shortCode);
    }

    /** Finds a link, asking Redis first and then MySQL. Null when there is none, or it has expired. */
    public Lookup lookUp(String shortCode){
        long start = System.nanoTime();
        String cachedUrl = shortCode.contains(":") ? null : redisTemplate.opsForValue().get(shortCode);
        // check Redis cache first
        if (cachedUrl != null) {
            return new Lookup(cachedUrl, "redis", millisecondsSince(start));
        }

        // if not in Redis, query DB
        UrlMapping mapping = urlRepository.findByShortCode(shortCode);
        if (mapping == null || mapping.isExpired()) {
            return null;
        }
        double milliseconds = millisecondsSince(start);
        // cache in Redis for future requests
        cache(mapping);
        return new Lookup(mapping.getOriginalUrl(), "mysql", milliseconds);
    }

    public void dropFromCache(String shortCode) {
        redisTemplate.delete(shortCode);
    }

    private void cache(UrlMapping mapping) {
        Duration time = CACHE_TIME;
        // never keep a link in Redis past its expiry
        if (mapping.getExpiresAt() != null) {
            Duration left = Duration.between(LocalDateTime.now(), mapping.getExpiresAt());
            time = left.compareTo(time) < 0 ? left : time;
        }
        if (time.toMillis() > 0) {
            redisTemplate.opsForValue().set(mapping.getShortCode(), mapping.getOriginalUrl(), time);
        }
    }

    private static double millisecondsSince(long start) {
        return Math.round((System.nanoTime() - start) / 10_000.0) / 100.0;
    }
}
