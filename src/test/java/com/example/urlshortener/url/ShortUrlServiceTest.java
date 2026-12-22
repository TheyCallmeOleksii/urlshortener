package com.example.urlshortener.url;

import com.example.urlshortener.common.LinkExpiredException;
import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

    @InjectMocks
    private ShortUrlService shortUrlService;

    @Test
    void createGeneratesNewCodeWhenFirstOneIsTaken() {
        User user = User.builder().username("student").build();
        when(userRepository.findByUsername("student")).thenReturn(Optional.of(user));
        when(shortUrlRepository.existsByShortCode(anyString())).thenReturn(true, false);
        when(shortUrlRepository.save(any(ShortUrl.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShortUrlResponse response = shortUrlService.create(
                new CreateShortUrlRequest("https://www.google.com", null), "student");

        assertEquals(7, response.shortCode().length());
        assertEquals(response.createdAt().plusDays(30), response.expiresAt());
        verify(shortUrlRepository, times(2)).existsByShortCode(anyString());
    }

    @Test
    void resolveDoesNotCountClickForExpiredLink() {
        ShortUrl url = ShortUrl.builder()
                .id(1L)
                .expiresAt(LocalDateTime.now().minusMinutes(1))
                .build();
        when(shortUrlRepository.findByShortCode("old1234")).thenReturn(Optional.of(url));

        assertThrows(LinkExpiredException.class, () -> shortUrlService.resolve("old1234"));
        verify(shortUrlRepository, never()).incrementClickCount(1L);
    }
}