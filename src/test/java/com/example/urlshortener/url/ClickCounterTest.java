package com.example.urlshortener.url;

import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
class ClickCounterTest {

    @SuppressWarnings("unused")
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShortUrlRepository shortUrlRepository;

    @Test
    @Transactional
    void expiredLinkIsNotCounted() {
        User user = userRepository.save(User.builder()
                .username("counter")
                .password("not-used")
                .build());
        ShortUrl url = shortUrlRepository.save(ShortUrl.builder()
                .shortCode("exp1234")
                .originalUrl("https://www.google.com")
                .createdAt(Instant.now().minus(2, ChronoUnit.DAYS))
                .expiresAt(Instant.now().minus(1, ChronoUnit.DAYS))
                .user(user)
                .build());

        assertEquals(0, shortUrlRepository.incrementClickCount(url.getId(), Instant.now()));
    }
}