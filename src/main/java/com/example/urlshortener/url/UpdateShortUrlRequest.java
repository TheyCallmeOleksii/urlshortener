package com.example.urlshortener.url;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

public record UpdateShortUrlRequest(
        @NotBlank(message = "URL is required")
        @Size(max = 2048, message = "URL must be at most 2048 characters long")
        @URL(
                regexp = "^https?://[^\\s<>\"{}|\\\\^`]+$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "URL must be a valid HTTP or HTTPS address"
        )
        String originalUrl,

        @Future(message = "Expiration date must be in the future")
        LocalDateTime expiresAt
) {
}