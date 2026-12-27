package com.example.urlshortener.url;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateShortUrlRequest(
        @NotBlank(message = "URL is required")
        @Size(max = 2048, message = "URL must be at most 2048 characters long")
        @HttpUrl
        String originalUrl,

        @Future(message = "Expiration date must be in the future")
        LocalDateTime expiresAt
) {
}