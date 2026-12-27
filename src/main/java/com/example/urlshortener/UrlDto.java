package com.example.urlshortener;

public class UrlDto {
    private long id;
    private String shortCode;
    private String shortUrl;

    public UrlDto(long id, String shortCode, String shortUrl) {
        this.id = id;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
    }

    public long getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }
    
    public String getShortUrl() {
        return shortUrl;
    }
}
