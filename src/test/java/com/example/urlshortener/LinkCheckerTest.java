package com.example.urlshortener;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinkCheckerTest {
    private final DemoSettings settings = new DemoSettings();
    private final LinkChecker checker = new LinkChecker(settings);

    @ParameterizedTest
    @ValueSource(strings = {"https://kuhdayy.dev/", "http://example.com:8080/a?b=c#d", "HTTPS://Sub.Example.co.uk", "https://xn--bcher-kva.example/"})
    void demoAllowsOrdinaryWebAddresses(String url) {
        settings.setEnabled(true);
        assertTrue(checker.isAllowed(url));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "kuhdayy.dev", "javascript:alert(1)", "data:text/html,hi", "ftp://example.com/", "https://bank.com@evil.example/",
            "http://localhost/", "http://127.0.0.1/", "http://2130706433/", "http://0x7f.1/", "http://[::1]/", "https://example.com/a b", "https:///x"})
    void demoRefusesTheRest(String url) {
        settings.setEnabled(true);
        assertFalse(checker.isAllowed(url));
    }

    @Test
    void demoRefusesVeryLongAddresses() {
        settings.setEnabled(true);
        assertFalse(checker.isAllowed("https://example.com/" + "a".repeat(LinkChecker.MAX_LENGTH)));
    }

    @Test
    void withoutTheDemoAnyTextIsAccepted() {
        assertTrue(checker.isAllowed("kuhdayy.dev"));
        assertFalse(checker.isAllowed(null));
    }
}
