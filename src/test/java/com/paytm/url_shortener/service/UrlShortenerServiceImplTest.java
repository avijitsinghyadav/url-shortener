package com.paytm.url_shortener.service;

import com.paytm.url_shortener.dto.ShortenRequest;
import com.paytm.url_shortener.dto.ShortenResponse;
import com.paytm.url_shortener.entity.UrlMapping;
import com.paytm.url_shortener.exception.AliasAlreadyExistsException;
import com.paytm.url_shortener.exception.ResourceNotFoundException;
import com.paytm.url_shortener.repository.UrlMappingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlShortenerServiceImplTest {

    @Mock
    private UrlMappingRepository repository;

    @InjectMocks
    private UrlShortenerServiceImpl service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "baseUrl", "http://localhost:8080");
    }

    @Test
    void shouldGenerateShortUrlSuccessfully() {

        ShortenRequest request = new ShortenRequest(
                "https://www.google.com",
                null
        );

        UrlMapping savedMapping = UrlMapping.builder()
                .id(1L)
                .originalUrl(request.getUrl())
                .createdAt(LocalDateTime.now())
                .build();

        when(repository.save(any(UrlMapping.class)))
                .thenReturn(savedMapping);

        ShortenResponse response = service.shortenUrl(request);

        assertNotNull(response);
        assertEquals("http://localhost:8080/1", response.getShortUrl());

        verify(repository, times(2)).save(any(UrlMapping.class));
    }

    @Test
    void shouldCreateCustomAliasSuccessfully() {

        ShortenRequest request = new ShortenRequest(
                "https://www.google.com",
                "google"
        );

        when(repository.existsByShortCode("google"))
                .thenReturn(false);

        when(repository.save(any(UrlMapping.class)))
                .thenReturn(new UrlMapping());

        ShortenResponse response = service.shortenUrl(request);

        assertEquals(
                "http://localhost:8080/google",
                response.getShortUrl()
        );

        verify(repository).save(any(UrlMapping.class));
    }

    @Test
    void shouldThrowExceptionWhenAliasAlreadyExists() {

        ShortenRequest request = new ShortenRequest(
                "https://www.google.com",
                "google"
        );

        when(repository.existsByShortCode("google"))
                .thenReturn(true);

        assertThrows(
                AliasAlreadyExistsException.class,
                () -> service.shortenUrl(request)
        );
    }

    @Test
    void shouldThrowExceptionForInvalidUrl() {

        ShortenRequest request = new ShortenRequest(
                "invalid-url",
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.shortenUrl(request)
        );
    }

    @Test
    void shouldReturnOriginalUrl() {

        UrlMapping mapping = UrlMapping.builder()
                .shortCode("abc")
                .originalUrl("https://www.google.com")
                .build();

        when(repository.findByShortCode("abc"))
                .thenReturn(Optional.of(mapping));

        String url = service.getOriginalUrl("abc");

        assertEquals("https://www.google.com", url);
    }

    @Test
    void shouldThrowExceptionWhenShortCodeNotFound() {

        when(repository.findByShortCode("xyz"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getOriginalUrl("xyz")
        );
    }
}