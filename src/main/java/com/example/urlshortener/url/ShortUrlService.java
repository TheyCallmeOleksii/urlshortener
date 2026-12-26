package com.example.urlshortener.url;

import com.example.urlshortener.common.LinkExpiredException;
import com.example.urlshortener.common.ResourceNotFoundException;
import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortUrlService {

    private static final int DEFAULT_LIFETIME_DAYS = 30;
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_PAGE_SIZE = 100;

    private final ShortUrlRepository shortUrlRepository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator shortCodeGenerator;

    @Value("${app.base-url}")
    private String baseUrl;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public ShortUrlResponse create(CreateShortUrlRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = request.expiresAt() != null
                ? request.expiresAt()
                : now.plusDays(DEFAULT_LIFETIME_DAYS);

        ShortUrl url = ShortUrl.builder()
                .originalUrl(request.originalUrl())
                .createdAt(now)
                .expiresAt(expiresAt)
                .user(user)
                .build();

        return toResponse(saveWithUniqueCode(url));
    }

    @Transactional(readOnly = true)
    public Page<ShortUrlResponse> getAll(String username, int page, int size) {
        return shortUrlRepository.findAllByUserUsername(username, pageRequest(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ShortUrlResponse> getActive(String username, int page, int size) {
        return shortUrlRepository
                .findAllByUserUsernameAndExpiresAtAfter(username, LocalDateTime.now(), pageRequest(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse getOne(String shortCode, String username) {
        return toResponse(findOwned(shortCode, username));
    }

    public ShortUrlResponse update(String shortCode, UpdateShortUrlRequest request, String username) {
        ShortUrl url = findOwned(shortCode, username);
        url.setOriginalUrl(request.originalUrl());
        if (request.expiresAt() != null) {
            url.setExpiresAt(request.expiresAt());
        }
        return toResponse(url);
    }

    public void delete(String shortCode, String username) {
        shortUrlRepository.delete(findOwned(shortCode, username));
    }

    public String resolve(String shortCode) {
        ShortUrl url = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        if (!url.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new LinkExpiredException("Short URL has expired");
        }
        shortUrlRepository.incrementClickCount(url.getId());
        return url.getOriginalUrl();
    }

    private Pageable pageRequest(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private ShortUrl saveWithUniqueCode(ShortUrl url) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String code = shortCodeGenerator.generate();
            url.setShortCode(code);
            try {
                return shortUrlRepository.save(url);
            } catch (DataIntegrityViolationException ex) {
                if (!shortUrlRepository.existsByShortCode(code)) {
                    throw ex;
                }
            }
        }
        throw new IllegalStateException("Could not generate a unique short code");
    }

    private ShortUrl findOwned(String shortCode, String username) {
        return shortUrlRepository.findByShortCodeAndUserUsername(shortCode, username)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
    }

    private ShortUrlResponse toResponse(ShortUrl url) {
        return ShortUrlResponse.from(url, baseUrl);
    }
}