package com.example.urlshortener.url;

import com.example.urlshortener.common.LinkExpiredException;
import com.example.urlshortener.common.ResourceNotFoundException;
import com.example.urlshortener.common.ShortCodeGenerationException;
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

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortUrlService {

    private static final int DEFAULT_LIFETIME_DAYS = 30;
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String EXPIRED_MESSAGE = "Short URL has expired";
    private static final String NOT_FOUND_MESSAGE = "Short URL not found";

    private final ShortUrlRepository shortUrlRepository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator shortCodeGenerator;

    @Value("${app.base-url}")
    private String baseUrl;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public ShortUrlResponse create(CreateShortUrlRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Instant now = Instant.now();
        Instant expiresAt = request.expiresAt() != null
                ? request.expiresAt()
                : now.plus(DEFAULT_LIFETIME_DAYS, ChronoUnit.DAYS);

        return toResponse(saveWithUniqueCode(request.originalUrl(), now, expiresAt, user));
    }

    @Transactional(readOnly = true)
    public Page<ShortUrlResponse> getAll(String username, int page, int size) {
        return shortUrlRepository.findAllByUserUsername(username, pageRequest(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ShortUrlResponse> getActive(String username, int page, int size) {
        return shortUrlRepository
                .findAllByUserUsernameAndExpiresAtAfter(username, Instant.now(), pageRequest(page, size))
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

    public URI resolve(String shortCode) {
        ShortUrl url = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_MESSAGE));
        if (!url.getExpiresAt().isAfter(Instant.now())) {
            throw new LinkExpiredException(EXPIRED_MESSAGE);
        }
        URI target = URI.create(url.getOriginalUrl());
        if (shortUrlRepository.incrementClickCount(url.getId(), Instant.now()) == 0) {
            if (shortUrlRepository.existsById(url.getId())) {
                throw new LinkExpiredException(EXPIRED_MESSAGE);
            }
            throw new ResourceNotFoundException(NOT_FOUND_MESSAGE);
        }
        return target;
    }

    private Pageable pageRequest(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    }

    private ShortUrl saveWithUniqueCode(String originalUrl, Instant createdAt,
                                        Instant expiresAt, User user) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            ShortUrl url = ShortUrl.builder()
                    .shortCode(shortCodeGenerator.generate())
                    .originalUrl(originalUrl)
                    .createdAt(createdAt)
                    .expiresAt(expiresAt)
                    .user(user)
                    .build();
            try {
                return shortUrlRepository.save(url);
            } catch (DataIntegrityViolationException ex) {
                if (!shortUrlRepository.existsByShortCode(url.getShortCode())) {
                    throw ex;
                }
            }
        }
        throw new ShortCodeGenerationException();
    }

    private ShortUrl findOwned(String shortCode, String username) {
        return shortUrlRepository.findByShortCodeAndUserUsername(shortCode, username)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_MESSAGE));
    }

    private ShortUrlResponse toResponse(ShortUrl url) {
        return ShortUrlResponse.from(url, baseUrl);
    }
}