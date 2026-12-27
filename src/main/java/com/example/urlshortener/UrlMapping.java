package com.example.urlshortener;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "urlmapping")

public class UrlMapping{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String originalUrl;
    
    // Base62 codes are case-sensitive, but MySQL's default collation treats 'A' and 'a' as equal
    @Column(unique = true, columnDefinition = "VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin")
    private String shortCode;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime expiresAt;

    public UrlMapping(){}
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id){
        this.id = id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl){
        this.originalUrl = originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode (String shortCode){
        this.shortCode = shortCode;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return expiresAt != null && !expiresAt.isAfter(LocalDateTime.now());
    }
}