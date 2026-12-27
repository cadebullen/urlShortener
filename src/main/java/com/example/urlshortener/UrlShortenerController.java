package com.example.urlshortener;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/api")

public class UrlShortenerController {
    private final UrlService urlService;
    private final LinkChecker linkChecker;
    private final DemoSettings settings;

    public UrlShortenerController(UrlService urlService, LinkChecker linkChecker, DemoSettings settings) {
        this.urlService = urlService;
        this.linkChecker = linkChecker;
        this.settings = settings;
    }

    // shorten URL endpoint
    @PostMapping("/shorten")
    public ResponseEntity<UrlDto> shortenUrl(@RequestBody UrlRequestDto request) {
        if (!linkChecker.isAllowed(request.getOriginalUrl())) {
            return ResponseEntity.badRequest().build();
        }

        UrlDto response = urlService.shortenUrl(request.getOriginalUrl());
        return ResponseEntity.ok(response);
    }

    // redirect endpoint. The public demo shows where the link goes instead of redirecting
    @GetMapping("/{shortCode}")
    public ResponseEntity<String> redirect(@PathVariable String shortCode) {
        Lookup lookup = urlService.lookUp(shortCode);

        if (lookup == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (settings.isEnabled()) {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; frame-ancestors 'none'")
                    .header("Cache-Control", "no-store")
                    .header("Referrer-Policy", "no-referrer")
                    .header("X-Robots-Tag", "noindex")
                    .body(PreviewPage.of(lookup.getOriginalUrl()));
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(lookup.getOriginalUrl()))
                .build();
    }

    // looks a link up as a redirect would, and says which store answered
    @GetMapping("/links/{shortCode}")
    public ResponseEntity<Lookup> lookUp(@PathVariable String shortCode) {
        Lookup lookup = urlService.lookUp(shortCode);
        return lookup == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(lookup);
    }

    // drops a link from Redis only, so the next lookup has to ask MySQL
    @DeleteMapping("/links/{shortCode}/cache")
    public ResponseEntity<Void> forget(@PathVariable String shortCode) {
        if (!shortCode.matches("[0-9A-Za-z]+")) {
            return ResponseEntity.badRequest().build(); // not a short code, so possibly another kind of key
        }
        urlService.dropFromCache(shortCode);
        return ResponseEntity.noContent().build();
    }
}
