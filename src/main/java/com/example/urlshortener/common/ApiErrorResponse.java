package com.example.urlshortener.common;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String message,
        Instant timestamp,
        Map<String, String> errors
) {
}