package com.example.urlshortener;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDateTime;

@Configuration
@EnableScheduling
@ConditionalOnProperty("demo.enabled")
public class DemoConfig implements WebMvcConfigurer {
    private final DemoSettings settings;
    private final RateLimiter rateLimiter;
    private final UrlRepository urlRepository;

    public DemoConfig(DemoSettings settings, RateLimiter rateLimiter, UrlRepository urlRepository) {
        this.settings = settings;
        this.rateLimiter = rateLimiter;
        this.urlRepository = urlRepository;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(settings.getAllowedOrigins().toArray(new String[0]))
                .allowedMethods("GET", "POST", "DELETE");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimiter).addPathPatterns("/api/**");
    }

    // Runs at start and then hourly, so a host that sleeps still clears old links when it wakes
    @Scheduled(fixedDelay = 3_600_000)
    @Transactional
    public void deleteExpiredLinks() {
        urlRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }
}
