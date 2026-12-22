package com.example.urlshortener.url;

import java.time.LocalDateTime;

public record ShortUrlResponse(
        String shortCode,
        String shortUrl,
        String originalUrl,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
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