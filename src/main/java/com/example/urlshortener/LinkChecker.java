package com.example.urlshortener;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** Decides which addresses may be shortened. */
@Component
public class LinkChecker {
    static final int MAX_LENGTH = 2048;

    private final DemoSettings settings;

    public LinkChecker(DemoSettings settings) {
        this.settings = settings;
    }

    public boolean isAllowed(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        if (!settings.isEnabled()) {
            return true;
        }
        if (url.length() > MAX_LENGTH) {
            return false;
        }
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            return false;
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost();
        // javascript: and data: links run code; user@host links and bare IP addresses are how fake sites hide
        return (scheme.equals("http") || scheme.equals("https"))
                && host != null
                && uri.getUserInfo() == null
                && host.matches("(?i)([a-z0-9]([a-z0-9-]*[a-z0-9])?\\.)+[a-z]([a-z0-9-]*[a-z0-9])");
    }
}
