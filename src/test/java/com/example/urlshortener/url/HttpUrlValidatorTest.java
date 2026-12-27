package com.example.urlshortener.url;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpUrlValidatorTest {

    private final HttpUrlValidator validator = new HttpUrlValidator();

    @Test
    void acceptsAddressWithHost() {
        assertTrue(validator.isValid("https://example.org/path?id=1", null));
        assertTrue(validator.isValid("HTTPS://example.org", null));
    }

    @Test
    void rejectsBrokenAddress() {
        assertFalse(validator.isValid("https:///path", null));
        assertFalse(validator.isValid("https://google.com/a b", null));
        assertFalse(validator.isValid("example.org", null));
        assertFalse(validator.isValid("mailto:user@example.org", null));
    }
}