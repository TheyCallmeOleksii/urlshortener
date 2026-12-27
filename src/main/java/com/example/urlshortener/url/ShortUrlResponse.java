package com.example.urlshortener.url;

import java.time.Instant;

public record ShortUrlResponse(
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiresAt,
        long clickCount,
        String username
) {

    static ShortUrlResponse from(ShortUrl url, String baseUrl) {
        return new ShortUrlResponse(
                url.getShortCode(),
                baseUrl + "/" + url.getShortCode(),
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getExpiresAt(),
                url.getClickCount(),
                url.getUser().getUsername()
        );
    }
}