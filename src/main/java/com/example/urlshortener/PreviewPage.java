package com.example.urlshortener;

import org.springframework.web.util.HtmlUtils;

/** What a public short link opens: the visitor sees where it goes before leaving. */
final class PreviewPage {
    private PreviewPage() {
    }

    static String of(String url) {
        String safe = HtmlUtils.htmlEscape(url);
        return "<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<meta name=\"robots\" content=\"noindex,nofollow\"><title>ScaleShort demo link</title><style>"
                + "body{margin:0;min-height:100vh;display:grid;place-items:center;background:#16324a;color:#fdeeda;font:18px/1.5 system-ui,sans-serif}"
                + "main{box-sizing:border-box;width:min(36rem,100%);padding:2rem}h1{font-size:1.6rem;margin:0 0 1rem}"
                + "p{margin:0 0 1.25rem}.to{overflow-wrap:anywhere;background:#2a1a2e;border-radius:.5rem;padding:1rem}"
                + "a{display:inline-block;background:#ffd15c;color:#2a1a2e;font-weight:700;border-radius:.5rem;padding:.7rem 1.2rem}"
                + "</style></head><body><main><h1>This short link goes to</h1><p class=\"to\">" + safe + "</p>"
                + "<p>A visitor made it with the ScaleShort demo. Only continue if you trust the address.</p>"
                + "<a rel=\"noopener noreferrer nofollow ugc\" href=\"" + safe + "\">Continue</a></main></body></html>";
    }
}
