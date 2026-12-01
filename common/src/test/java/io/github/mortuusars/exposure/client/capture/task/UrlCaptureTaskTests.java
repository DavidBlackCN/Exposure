package io.github.mortuusars.exposure.client.capture.task;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlCaptureTaskTests {
    @Test
    void emptyConfigEntriesDoNotAuthorizeOtherDomains() {
        List<String> domains = List.of("raw.githubusercontent.com", "");
        List<String> suffixes = List.of(".imgur.com", "");

        assertTrue(UrlCaptureTask.isAllowedHost("raw.githubusercontent.com", domains, suffixes));
        assertTrue(UrlCaptureTask.isAllowedHost("i.imgur.com", domains, suffixes));
        assertFalse(UrlCaptureTask.isAllowedHost("imgur.com", domains, suffixes));
        assertFalse(UrlCaptureTask.isAllowedHost("example.org", domains, suffixes));
    }
}
