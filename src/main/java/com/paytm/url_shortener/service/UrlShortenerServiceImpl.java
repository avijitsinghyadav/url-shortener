package com.paytm.url_shortener.service;

import com.paytm.url_shortener.dto.ShortenRequest;
import com.paytm.url_shortener.dto.ShortenResponse;
import com.paytm.url_shortener.entity.UrlMapping;
import com.paytm.url_shortener.exception.AliasAlreadyExistsException;
import com.paytm.url_shortener.exception.ResourceNotFoundException;
import com.paytm.url_shortener.repository.UrlMappingRepository;
import com.paytm.url_shortener.util.Base62Encoder;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;

@Service
@Transactional
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private final UrlMappingRepository repository;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlShortenerServiceImpl(UrlMappingRepository repository) {
        this.repository = repository;
    }

    @Override
    public ShortenResponse shortenUrl(ShortenRequest request) {

        validateUrl(request.getUrl());

        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(request.getUrl())
                .createdAt(LocalDateTime.now())
                .build();

        String shortCode;

        // Custom Alias
        if (request.getAlias() != null && !request.getAlias().isBlank()) {

            if (repository.existsByShortCode(request.getAlias())) {
                throw new AliasAlreadyExistsException("Alias already exists");
            }

            shortCode = request.getAlias();
            mapping.setShortCode(shortCode);

            repository.save(mapping);

        } else {

            // Save first to generate database ID
            mapping = repository.save(mapping);

            shortCode = Base62Encoder.encode(mapping.getId());

            mapping.setShortCode(shortCode);

            repository.save(mapping);
        }

        return new ShortenResponse(baseUrl + "/" + shortCode);
    }

    @Override
    public String getOriginalUrl(String shortCode) {

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Short URL not found"));

        return mapping.getOriginalUrl();
    }

    private void validateUrl(String url) {

        try {

            URI uri = new URI(url);

            if (uri.getScheme() == null ||
                    !(uri.getScheme().equalsIgnoreCase("http")
                            || uri.getScheme().equalsIgnoreCase("https"))) {

                throw new IllegalArgumentException("Only HTTP/HTTPS URLs are allowed");
            }

            if (uri.getHost() == null) {
                throw new IllegalArgumentException("Invalid URL");
            }

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL");
        }
    }
}