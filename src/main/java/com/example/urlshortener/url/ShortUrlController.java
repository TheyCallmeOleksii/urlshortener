package com.example.urlshortener.url;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
@Tag(name = "Short URLs", description = "Manage your short URLs")
public class ShortUrlController {

    private final ShortUrlService shortUrlService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShortUrlResponse create(@Valid @RequestBody CreateShortUrlRequest request, Principal principal) {
        return shortUrlService.create(request, principal.getName());
    }

    @GetMapping
    public List<ShortUrlResponse> getAll(Principal principal) {
        return shortUrlService.getAll(principal.getName());
    }

    @GetMapping("/active")
    public List<ShortUrlResponse> getActive(Principal principal) {
        return shortUrlService.getActive(principal.getName());
    }

    @GetMapping("/{shortCode}")
    public ShortUrlResponse getOne(@PathVariable String shortCode, Principal principal) {
        return shortUrlService.getOne(shortCode, principal.getName());
    }

    @PutMapping("/{shortCode}")
    public ShortUrlResponse update(
            @PathVariable String shortCode,
            @Valid @RequestBody CreateShortUrlRequest request,
            Principal principal
    ) {
        return shortUrlService.update(shortCode, request, principal.getName());
    }

    @DeleteMapping("/{shortCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String shortCode, Principal principal) {
        shortUrlService.delete(shortCode, principal.getName());
    }
}