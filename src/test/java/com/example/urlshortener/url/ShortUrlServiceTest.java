package com.example.urlshortener.url;

import com.example.urlshortener.common.LinkExpiredException;
import com.example.urlshortener.common.ResourceNotFoundException;
import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    @Mock
    private ShortUrlRepository shortUrlRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShortCodeGenerator shortCodeGenerator;

    @InjectMocks
    private ShortUrlService shortUrlService;

    @Test
    void createRetriesWithNewCodeAfterCollision() {
        User user = User.builder().username("student").build();
        when(userRepository.findByUsername("student")).thenReturn(Optional.of(user));
        when(shortCodeGenerator.generate()).thenReturn("first11", "second2");
        when(shortUrlRepository.save(any(ShortUrl.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(shortUrlRepository.existsByShortCode("first11")).thenReturn(true);

        ShortUrlResponse response = shortUrlService.create(
                new CreateShortUrlRequest("https://www.google.com", null), "student");

        assertEquals("second2", response.shortCode());
        assertEquals(response.createdAt().plus(30, ChronoUnit.DAYS), response.expiresAt());
        verify(shortUrlRepository, times(2)).save(any(ShortUrl.class));
    }

    @Test
    void resolveDoesNotCountClickForExpiredLink() {
        ShortUrl url = ShortUrl.builder()
                .id(1L)
                .expiresAt(Instant.now().minus(1, ChronoUnit.MINUTES))
                .build();
        when(shortUrlRepository.findByShortCode("old1234")).thenReturn(Optional.of(url));

        assertThrows(LinkExpiredException.class, () -> shortUrlService.resolve("old1234"));
        verify(shortUrlRepository, never()).incrementClickCount(eq(1L), any(Instant.class));
    }

    @Test
    void resolveFailsWhenLinkWasDeletedMeanwhile() {
        givenActiveLinkThatCannotBeCounted();

        assertThrows(ResourceNotFoundException.class, () -> shortUrlService.resolve("gone123"));
    }

    @Test
    void resolveFailsWhenLinkExpiredMeanwhile() {
        givenActiveLinkThatCannotBeCounted();
        when(shortUrlRepository.existsById(1L)).thenReturn(true);

        assertThrows(LinkExpiredException.class, () -> shortUrlService.resolve("gone123"));
    }

    private void givenActiveLinkThatCannotBeCounted() {
        ShortUrl url = ShortUrl.builder()
                .id(1L)
                .originalUrl("https://www.google.com")
                .expiresAt(Instant.now().plus(1, ChronoUnit.DAYS))
                .build();
        when(shortUrlRepository.findByShortCode("gone123")).thenReturn(Optional.of(url));
        when(shortUrlRepository.incrementClickCount(eq(1L), any(Instant.class))).thenReturn(0);
    }
}