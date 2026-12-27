package com.example.urlshortener;

/** A found link, and which store answered. */
public class Lookup {
    private final String originalUrl;
    private final String servedFrom;
    private final double milliseconds;

    public Lookup(String originalUrl, String servedFrom, double milliseconds) {
        this.originalUrl = originalUrl;
        this.servedFrom = servedFrom;
        this.milliseconds = milliseconds;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getServedFrom() {
        return servedFrom;
    }

    public double getMilliseconds() {
        return milliseconds;
    }
}
