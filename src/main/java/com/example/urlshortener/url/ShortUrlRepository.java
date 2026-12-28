package com.example.urlshortener.url;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    boolean existsByShortCode(String shortCode);

    Optional<ShortUrl> findByShortCode(String shortCode);

    Optional<ShortUrl> findByShortCodeAndUserUsername(String shortCode, String username);

    Page<ShortUrl> findAllByUserUsername(String username, Pageable pageable);

    Page<ShortUrl> findAllByUserUsernameAndExpiresAtAfter(String username, Instant moment, Pageable pageable);

    @Modifying
    @Query("update ShortUrl s set s.clickCount = s.clickCount + 1 where s.id = :id and s.expiresAt > :now")
    int incrementClickCount(@Param("id") Long id, @Param("now") Instant now);
}