package com.example.urlshortener.url;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@SecurityRequirements
@Tag(name = "Redirect", description = "Public redirect by short code")
public class RedirectController {

    private final ShortUrlService shortUrlService;

    @GetMapping("/{shortCode:[A-Za-z0-9]{6,8}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(shortUrlService.resolve(shortCode))
                .cacheControl(CacheControl.noStore())
                .build();
    }
}