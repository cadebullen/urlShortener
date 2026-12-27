package com.example.urlshortener;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Limits for running ScaleShort where anyone can reach it. All of them are off unless demo.enabled is true. */
@ConfigurationProperties(prefix = "demo")
public class DemoSettings {
    private boolean enabled = false;
    /** Pages allowed to call the API from a browser. A * matches any run of characters. */
    private List<String> allowedOrigins = List.of();
    /** Header the host's proxy sets to the visitor's address. Leave empty to use the connection's own address. */
    private String clientIpHeader = "";
    private int linkLifetimeHours = 24;
    private int createsPerMinute = 10;
    private int readsPerMinute = 60;
    /** Across all visitors, so that no crowd of addresses can fill the database. */
    private int createsPerDay = 500;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public List<String> getAllowedOrigins() { return allowedOrigins; }
    public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    public String getClientIpHeader() { return clientIpHeader; }
    public void setClientIpHeader(String clientIpHeader) { this.clientIpHeader = clientIpHeader; }
    public int getLinkLifetimeHours() { return linkLifetimeHours; }
    public void setLinkLifetimeHours(int linkLifetimeHours) { this.linkLifetimeHours = linkLifetimeHours; }
    public int getCreatesPerMinute() { return createsPerMinute; }
    public void setCreatesPerMinute(int createsPerMinute) { this.createsPerMinute = createsPerMinute; }
    public int getReadsPerMinute() { return readsPerMinute; }
    public void setReadsPerMinute(int readsPerMinute) { this.readsPerMinute = readsPerMinute; }
    public int getCreatesPerDay() { return createsPerDay; }
    public void setCreatesPerDay(int createsPerDay) { this.createsPerDay = createsPerDay; }
}
